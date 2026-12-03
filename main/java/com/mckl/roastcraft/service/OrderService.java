package com.mckl.roastcraft.service;

import com.mckl.roastcraft.dto.CartItemDto;
import com.mckl.roastcraft.dto.OrderCreateForm;
import com.mckl.roastcraft.dto.OrderItemForm;
import com.mckl.roastcraft.exception.BusinessRuleException;
import com.mckl.roastcraft.exception.ResourceNotFoundException;
import com.mckl.roastcraft.model.*;
import com.mckl.roastcraft.model.enums.OrderStatus;
import com.mckl.roastcraft.repository.OrderItemRepository;
import com.mckl.roastcraft.repository.OrderRepository;
import com.mckl.roastcraft.repository.ProductVariantRepository;
import com.mckl.roastcraft.service.pricing.PricingContext;
import com.mckl.roastcraft.service.pricing.PricingStrategy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Orchestrates order lifecycle, order item CRUD, inventory stock reconciliation,
 * and polymorphic loyalty pricing.
 */
@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final ProductVariantRepository variantRepository;
    private final CustomerService customerService;
    private final PricingContext pricingContext;

    public OrderService(OrderRepository orderRepository,
                        OrderItemRepository orderItemRepository,
                        ProductVariantRepository variantRepository,
                        CustomerService customerService,
                        PricingContext pricingContext) {
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.variantRepository = variantRepository;
        this.customerService = customerService;
        this.pricingContext = pricingContext;
    }

    @Transactional(readOnly = true)
    public List<Order> findAll(OrderStatus statusFilter) {
        return orderRepository.findAllWithDetails(statusFilter);
    }

    @Transactional(readOnly = true)
    public Order findByIdWithDetails(Long id) {
        return orderRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order with ID " + id + " was not found."));
    }

    @Transactional(readOnly = true)
    public BigDecimal getActiveRevenue() {
        return orderRepository.sumActiveRevenue();
    }

    @Transactional
    public Order placeOrderFromCart(Long customerId, String shippingAddress, String notes, List<CartItemDto> cartItems) {
        if (cartItems == null || cartItems.isEmpty()) {
            throw new BusinessRuleException("Your shopping cart is empty. Add coffee beans before placing an order.");
        }

        Customer customer = customerService.findById(customerId);
        Order order = buildNewOrder(customer, shippingAddress, notes);

        for (CartItemDto cartItem : cartItems) {
            ProductVariant variant = variantRepository.findByIdWithDetails(cartItem.getVariantId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Coffee variant with ID " + cartItem.getVariantId() + " no longer exists."));
            ensurePurchasable(variant);
            variant.deductStock(cartItem.getQuantity());
            variantRepository.save(variant);
            order.addItem(new OrderItem(variant, cartItem.getQuantity()));
        }

        PricingStrategy strategy = pricingContext.resolveStrategy(customer);
        order.recalculateTotals(strategy);
        return orderRepository.save(order);
    }

    @Transactional
    public Order createManualOrder(OrderCreateForm form) {
        Customer customer = customerService.findById(form.getCustomerId());
        ProductVariant variant = variantRepository.findByIdWithDetails(form.getVariantId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Product variant with ID " + form.getVariantId() + " was not found."));
        ensurePurchasable(variant);

        variant.deductStock(form.getQuantity());
        variantRepository.save(variant);

        Order order = buildNewOrder(customer, form.getShippingAddress(), form.getNotes());
        order.addItem(new OrderItem(variant, form.getQuantity()));
        order.recalculateTotals(pricingContext.resolveStrategy(customer));
        return orderRepository.save(order);
    }

    @Transactional
    public Order updateOrderMetadata(Long orderId, OrderStatus targetStatus, String shippingAddress, String notes) {
        Order order = findByIdWithDetails(orderId);
        OrderStatus previousStatus = order.getStatus();

        if (targetStatus != null && targetStatus != previousStatus) {
            order.transitionStatus(targetStatus);
            if (targetStatus == OrderStatus.CANCELLED) {
                restoreOrderInventory(order);
            }
        }

        if (shippingAddress != null && !shippingAddress.trim().isEmpty()) {
            order.setShippingAddress(shippingAddress.trim());
        }
        order.setNotes(notes);
        return orderRepository.save(order);
    }

    @Transactional
    public Order addOrIncrementOrderItem(Long orderId, OrderItemForm form) {
        Order order = findByIdWithDetails(orderId);
        ensureOrderEditable(order);

        ProductVariant variant = variantRepository.findByIdWithDetails(form.getVariantId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Product variant with ID " + form.getVariantId() + " was not found."));
        ensurePurchasable(variant);

        variant.deductStock(form.getQuantity());
        variantRepository.save(variant);

        OrderItem existing = order.getItems().stream()
                .filter(i -> i.getVariant().getId().equals(variant.getId()))
                .findFirst()
                .orElse(null);

        if (existing != null) {
            existing.setQuantity(existing.getQuantity() + form.getQuantity());
        } else {
            order.addItem(new OrderItem(variant, form.getQuantity()));
        }

        order.recalculateTotals(pricingContext.resolveStrategy(order.getCustomer()));
        return orderRepository.save(order);
    }

    @Transactional
    public Order updateOrderItemQuantity(Long orderId, Long itemId, int newQuantity) {
        if (newQuantity < 1 || newQuantity > 500) {
            throw new BusinessRuleException("Item quantity must be between 1 and 500.");
        }

        Order order = findByIdWithDetails(orderId);
        ensureOrderEditable(order);

        OrderItem item = order.getItems().stream()
                .filter(i -> i.getId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Order item with ID " + itemId + " was not found."));

        int delta = newQuantity - item.getQuantity();
        ProductVariant variant = item.getVariant();
        if (delta > 0) {
            variant.deductStock(delta);
        } else if (delta < 0) {
            variant.restoreStock(-delta);
        }
        variantRepository.save(variant);

        item.setQuantity(newQuantity);
        order.recalculateTotals(pricingContext.resolveStrategy(order.getCustomer()));
        return orderRepository.save(order);
    }

    @Transactional
    public Order removeOrderItem(Long orderId, Long itemId) {
        Order order = findByIdWithDetails(orderId);
        ensureOrderEditable(order);

        if (order.getItems().size() <= 1) {
            throw new BusinessRuleException(
                    "An order must keep at least one item. Cancel or delete the order instead.");
        }

        OrderItem item = order.getItems().stream()
                .filter(i -> i.getId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Order item with ID " + itemId + " was not found."));

        ProductVariant variant = item.getVariant();
        variant.restoreStock(item.getQuantity());
        variantRepository.save(variant);

        order.removeItem(item);
        orderItemRepository.delete(item);
        order.recalculateTotals(pricingContext.resolveStrategy(order.getCustomer()));
        return orderRepository.save(order);
    }

    @Transactional
    public void deleteOrder(Long orderId) {
        Order order = findByIdWithDetails(orderId);
        if (order.getStatus() == OrderStatus.SHIPPED || order.getStatus() == OrderStatus.DELIVERED) {
            throw new BusinessRuleException(
                    "Shipped or delivered orders cannot be deleted for audit compliance.");
        }
        if (order.getStatus() != OrderStatus.CANCELLED) {
            restoreOrderInventory(order);
        }
        orderRepository.delete(order);
    }

    private Order buildNewOrder(Customer customer, String shippingAddress, String notes) {
        Order order = new Order();
        order.setOrderNumber(generateOrderNumber());
        order.setCustomer(customer);
        order.setOrderDate(LocalDateTime.now());
        order.setStatus(OrderStatus.PENDING);
        order.setShippingAddress(shippingAddress);
        order.setNotes(notes);
        return order;
    }

    private void ensureOrderEditable(Order order) {
        if (!order.getStatus().isEditable()) {
            throw new BusinessRuleException(
                    "Order items can only be modified while the order is Pending or Paid.");
        }
    }

    private void ensurePurchasable(ProductVariant variant) {
        if (!variant.isAvailable() || !variant.getProduct().isActive()) {
            throw new BusinessRuleException(
                    variant.getDisplayLabel() + " is currently unavailable for purchase.");
        }
    }

    private void restoreOrderInventory(Order order) {
        for (OrderItem item : order.getItems()) {
            ProductVariant variant = item.getVariant();
            variant.restoreStock(item.getQuantity());
            variantRepository.save(variant);
        }
    }

    private String generateOrderNumber() {
        String datePart = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        int suffix = ThreadLocalRandom.current().nextInt(1000, 9999);
        return "ORD-" + datePart + "-" + suffix;
    }
}
