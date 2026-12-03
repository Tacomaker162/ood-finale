package com.mckl.roastcraft.controller;

import com.mckl.roastcraft.dto.OrderCreateForm;
import com.mckl.roastcraft.dto.OrderItemForm;
import com.mckl.roastcraft.exception.RoastCraftException;
import com.mckl.roastcraft.model.Order;
import com.mckl.roastcraft.model.enums.OrderStatus;
import com.mckl.roastcraft.service.CustomerService;
import com.mckl.roastcraft.service.OrderService;
import com.mckl.roastcraft.service.VariantService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Admin MVC controller managing manual order creation, status filtering, workflow
 * transitions, shipping metadata updates, and line-item CRUD with inventory sync.
 */
@Controller
@RequestMapping("/admin/orders")
public class OrderController {

    private final OrderService orderService;
    private final CustomerService customerService;
    private final VariantService variantService;

    /** Injects order, customer, and variant services for admin order workflows. */
    public OrderController(OrderService orderService,
                           CustomerService customerService,
                           VariantService variantService) {
        this.orderService = orderService;
        this.customerService = customerService;
        this.variantService = variantService;
    }

    /** Lists all customer orders, optionally filtered by {@link OrderStatus}. */
    @GetMapping
    public String list(@RequestParam(required = false) OrderStatus status, Model model) {
        model.addAttribute("orders", orderService.findAll(status));
        model.addAttribute("statuses", OrderStatus.values());
        model.addAttribute("selectedStatus", status);
        return "admin/orders/list";
    }

    /** Displays the manual admin order creation screen with active customers and SKUs. */
    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("orderCreateForm", new OrderCreateForm());
        model.addAttribute("customers", customerService.findAll());
        model.addAttribute("variants", variantService.findAllPurchasable());
        return "admin/orders/new";
    }

    /** Validates and creates a new manual order, then opens its detail view to add more items. */
    @PostMapping("/create")
    public String create(@Valid @ModelAttribute("orderCreateForm") OrderCreateForm form,
                         BindingResult bindingResult,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("customers", customerService.findAll());
            model.addAttribute("variants", variantService.findAllPurchasable());
            return "admin/orders/new";
        }
        try {
            Order order = orderService.createManualOrder(form);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Order " + order.getOrderNumber() + " created. You can add more items below.");
            return "redirect:/admin/orders/" + order.getId();
        } catch (RoastCraftException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("customers", customerService.findAll());
            model.addAttribute("variants", variantService.findAllPurchasable());
            return "admin/orders/new";
        }
    }

    /** Renders a single order's full breakdown, permitted status transitions, and item editor. */
    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        Order order = orderService.findByIdWithDetails(id);
        model.addAttribute("order", order);
        model.addAttribute("allowedStatuses", order.getStatus().allowedNextStatuses());
        model.addAttribute("variants", variantService.findAllPurchasable());
        if (!model.containsAttribute("orderItemForm")) {
            model.addAttribute("orderItemForm", new OrderItemForm());
        }
        return "admin/orders/detail";
    }

    /** Updates order workflow status, shipping address, and notes via {@link OrderService}. */
    @PostMapping("/{id}/update")
    public String updateMetadata(@PathVariable Long id,
                                 @RequestParam OrderStatus status,
                                 @RequestParam String shippingAddress,
                                 @RequestParam(required = false) String notes,
                                 RedirectAttributes redirectAttributes) {
        try {
            orderService.updateOrderMetadata(id, status, shippingAddress, notes);
            redirectAttributes.addFlashAttribute("successMessage", "Order details and status updated.");
        } catch (RoastCraftException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/orders/" + id;
    }

    /** Adds a coffee variant (or increments an existing line) on an editable order. */
    @PostMapping("/{id}/items/add")
    public String addItem(@PathVariable Long id,
                          @Valid @ModelAttribute("orderItemForm") OrderItemForm form,
                          BindingResult bindingResult,
                          Model model,
                          RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            Order order = orderService.findByIdWithDetails(id);
            model.addAttribute("order", order);
            model.addAttribute("allowedStatuses", order.getStatus().allowedNextStatuses());
            model.addAttribute("variants", variantService.findAllPurchasable());
            return "admin/orders/detail";
        }
        try {
            orderService.addOrIncrementOrderItem(id, form);
            redirectAttributes.addFlashAttribute("successMessage", "Order item added and totals recalculated.");
        } catch (RoastCraftException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/orders/" + id;
    }

    /** Updates quantity for one order line item and reconciles inventory delta. */
    @PostMapping("/{orderId}/items/{itemId}/update")
    public String updateItemQuantity(@PathVariable Long orderId,
                                     @PathVariable Long itemId,
                                     @RequestParam int quantity,
                                     RedirectAttributes redirectAttributes) {
        try {
            orderService.updateOrderItemQuantity(orderId, itemId, quantity);
            redirectAttributes.addFlashAttribute("successMessage", "Order item quantity updated.");
        } catch (RoastCraftException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/orders/" + orderId;
    }

    /** Removes a line item from an editable order and refunds its stock back to inventory. */
    @PostMapping("/{orderId}/items/{itemId}/delete")
    public String removeItem(@PathVariable Long orderId,
                             @PathVariable Long itemId,
                             RedirectAttributes redirectAttributes) {
        try {
            orderService.removeOrderItem(orderId, itemId);
            redirectAttributes.addFlashAttribute("successMessage", "Order item removed and stock restored.");
        } catch (RoastCraftException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/orders/" + orderId;
    }

    /** Deletes an unshipped order and restores stock if not previously cancelled. */
    @PostMapping("/{id}/delete")
    public String deleteOrder(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            orderService.deleteOrder(id);
            redirectAttributes.addFlashAttribute("successMessage", "Order deleted and stock reconciled.");
        } catch (RoastCraftException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/orders";
    }
}
