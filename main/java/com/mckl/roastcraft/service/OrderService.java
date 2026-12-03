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

    /** Injects repositories, CustomerService, and PricingContext for end-to-end order processing. */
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

    /** Lists orders with customer and line-item details, optionally filtered by status. */
    @Transactional(readOnly = true)
    public List<Order> findAll(OrderStatus statusFilter) {
        return orderRepository.findAllWithDetails(statusFilter);
    }

    /** Loads a single order with full customer and line-item graph or throws 404. */
    @Transactional(readOnly = true)
    public Order findByIdWithDetails(Long id) {
        return orderRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order with ID " + id + " was not found."));
    }

    /** Computes cumulative revenue across all non-cancelled orders. */
    @Transactional(readOnly = true)
    public BigDecimal getActiveRevenue() {
        return orderRepository.sumActiveRevenue();
    }

    /**
     * Converts the user's shopping cart into a persisted {@link Order} transactionally:
     * validates non-empty cart, verifies availability, atomically deducts inventory,
     * applies loyalty pricing, and saves the order aggregate.
     */
    @Transactional
    public Order placeOrderFromCart(Long customerId, String shippingAddress, String notes, List<CartItemDto> cartItems) {
        if (cartItems == null || cartItems.isEmpty()) {
            throw new BusinessRuleException("Your shopping cart is empty. Add coffee beans before placing an order.");
        }

        Customer customer = customerService.findById(customerId);
        Order order = buildNewOrder(customer, shippingAddress, notes);

        for (CartItemDto cartItem : cartItems) {
            if (cartItem.getQuantity() < 1 || cartItem.getQuantity() > 500) {
                throw new BusinessRuleException("Each item quantity must be between 1 and 500.");
            }
            ProductVariant variant = variantRepository.findByIdWithDetails(cartItem.getVariantId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Coffee variant with ID " + cartItem.getVariantId() + " no longer exists."));
            ensurePurchasable(variant);
            // Deduct live stock inside the transaction; rolls back automatically if a later item fails
            variant.deductStock(cartItem.getQuantity());
            variantRepository.save(variant);

            // Merge quantities if duplicate variant entries appear in cartItems so uq_order_variant holds
            OrderItem existing = order.getItems().stream()
                    .filter(i -> i.getVariant().getId().equals(variant.getId()))
                    .findFirst()
                    .orElse(null);
            if (existing != null) {
                int mergedQty = existing.getQuantity() + cartItem.getQuantity();
                if (mergedQty > 500) {
                    throw new BusinessRuleException("Quantity cannot exceed 500 per line item.");
                }
                existing.setQuantity(mergedQty);
            } else {
                order.addItem(new OrderItem(variant, cartItem.getQuantity()));
            }
        }

        // Resolve discount strategy according to customer's LoyaltyTier
        PricingStrategy strategy = pricingContext.resolveStrategy(customer);
        order.recalculateTotals(strategy);
        return orderRepository.save(order);
    }

    /**
     * Creates a new admin-initiated order with an initial variant line item,
     * deducting stock and calculating loyalty discounts atomically.
     */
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

    /**
     * Updates order status, shipping address, and notes; restores all line-item stock
     * back to inventory if the order transitions into {@link OrderStatus#CANCELLED}.
     */
    @Transactional
    public Order updateOrderMetadata(Long orderId, OrderStatus targetStatus, String shippingAddress, String notes) {
        Order order = findByIdWithDetails(orderId);
        OrderStatus previousStatus = order.getStatus();

        if (targetStatus != null && targetStatus != previousStatus) {
            order.transitionStatus(targetStatus);
            // Refund reserved stock only upon entering CANCELLED for the first time
            if (targetStatus == OrderStatus.CANCELLED) {
                restoreOrderInventory(order);
            }
        }

        if (shippingAddress != null) {
            String trimmedAddress = shippingAddress.trim();
            if (trimmedAddress.length() < 5 || trimmedAddress.length() > 300) {
                throw new BusinessRuleException("Shipping address must be between 5 and 300 characters.");
            }
            order.setShippingAddress(trimmedAddress);
        }
        if (notes != null && notes.trim().length() > 500) {
            throw new BusinessRuleException("Order notes cannot exceed 500 characters.");
        }
        order.setNotes(notes);
        return orderRepository.save(order);
    }

    /**
     * Adds a variant to an editable order (PENDING/PAID) or merges quantity into an
     * existing line item for that same variant, then deducts stock and recalculates totals.
     */
    @Transactional
    public Order addOrIncrementOrderItem(Long orderId, OrderItemForm form) {
        Order order = findByIdWithDetails(orderId);
        ensureOrderEditable(order);

        ProductVariant variant = variantRepository.findByIdWithDetails(form.getVariantId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Product variant with ID " + form.getVariantId() + " was not found."));
        ensurePurchasable(variant);

        // Merge with existing line item to respect the uq_order_variant table constraint
        OrderItem existing = order.getItems().stream()
                .filter(i -> i.getVariant().getId().equals(variant.getId()))
                .findFirst()
                .orElse(null);

        if (existing != null) {
            int mergedQty = existing.getQuantity() + form.getQuantity();
            if (mergedQty > 500) {
                throw new BusinessRuleException("Quantity cannot exceed 500 per line item.");
            }
            variant.deductStock(form.getQuantity());
            variantRepository.save(variant);
            existing.setQuantity(mergedQty);
        } else {
            variant.deductStock(form.getQuantity());
            variantRepository.save(variant);
            order.addItem(new OrderItem(variant, form.getQuantity()));
        }

        order.recalculateTotals(pricingContext.resolveStrategy(order.getCustomer()));
        return orderRepository.save(order);
    }

    /**
     * Adjusts an existing order item's quantity up or down, reconciling the difference
     * (delta) against {@link ProductVariant} stock and recalculating order totals.
     */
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

        // Positive delta deducts additional stock; negative delta returns surplus stock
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

    /**
     * Removes a single item from an editable order and restores its stock, refusing to
     * leave an order completely empty.
     */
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

    /**
     * Deletes a non-shipped/non-delivered order, restoring inventory first if the order
     * was not already cancelled (preventing double-restoration).
     */
    @Transactional
    public void deleteOrder(Long orderId) {
        Order order = findByIdWithDetails(orderId);
        if (order.getStatus() == OrderStatus.SHIPPED || order.getStatus() == OrderStatus.DELIVERED) {
            throw new BusinessRuleException(
                    "Shipped or delivered orders cannot be deleted for audit compliance.");
        }
        // Avoid double-restoring stock if items were already returned on cancellation
        if (order.getStatus() != OrderStatus.CANCELLED) {
            restoreOrderInventory(order);
        }
        orderRepository.delete(order);
    }

    /** Initializes a new PENDING Order aggregate with a generated order number and timestamp. */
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

    /** Guards line-item mutations once an order has progressed past PENDING/PAID. */
    private void ensureOrderEditable(Order order) {
        if (!order.getStatus().isEditable()) {
            throw new BusinessRuleException(
                    "Order items can only be modified while the order is Pending or Paid.");
        }
    }

    /** Verifies both the variant availability toggle and parent product active status. */
    private void ensurePurchasable(ProductVariant variant) {
        if (!variant.isAvailable() || !variant.getProduct().isActive()) {
            throw new BusinessRuleException(
                    variant.getDisplayLabel() + " is currently unavailable for purchase.");
        }
    }

    /** Loops over every order line item and returns reserved quantities back to stock. */
    private void restoreOrderInventory(Order order) {
        for (OrderItem item : order.getItems()) {
            ProductVariant variant = item.getVariant();
            variant.restoreStock(item.getQuantity());
            variantRepository.save(variant);
        }
    }

    /** Generates a readable date-stamped reference number in {@code ORD-yyyyMMdd-XXXX} format. */
    private String generateOrderNumber() {
        String datePart = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        int suffix = ThreadLocalRandom.current().nextInt(1000, 9999);
        return "ORD-" + datePart + "-" + suffix;
    }
}
