package com.mckl.roastcraft.controller;

import com.mckl.roastcraft.dto.CartItemDto;
import com.mckl.roastcraft.dto.CheckoutForm;
import com.mckl.roastcraft.exception.RoastCraftException;
import com.mckl.roastcraft.model.Customer;
import com.mckl.roastcraft.model.Order;
import com.mckl.roastcraft.model.Product;
import com.mckl.roastcraft.model.enums.RoastLevel;
import com.mckl.roastcraft.service.*;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

/**
 * Customer-facing online coffee bean storefront, product selector, cart, and checkout flow.
 */
@Controller
@RequestMapping("/store")
public class StoreController {

    private final ProductService productService;
    private final CategoryService categoryService;
    private final CustomerService customerService;
    private final CartService cartService;
    private final OrderService orderService;

    public StoreController(ProductService productService,
                           CategoryService categoryService,
                           CustomerService customerService,
                           CartService cartService,
                           OrderService orderService) {
        this.productService = productService;
        this.categoryService = categoryService;
        this.customerService = customerService;
        this.cartService = cartService;
        this.orderService = orderService;
    }

    @GetMapping
    public String catalog(@RequestParam(required = false) Long categoryId,
                          @RequestParam(required = false) RoastLevel roastLevel,
                          @RequestParam(required = false) String keyword,
                          Model model) {
        model.addAttribute("products", productService.searchStorefront(categoryId, roastLevel, keyword));
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("roastLevels", RoastLevel.values());
        model.addAttribute("selectedCategoryId", categoryId);
        model.addAttribute("selectedRoastLevel", roastLevel);
        model.addAttribute("keyword", keyword != null ? keyword : "");
        return "store/catalog";
    }

    @GetMapping("/products/{id}")
    public String productDetail(@PathVariable Long id, Model model) {
        Product product = productService.findByIdWithDetails(id);
        model.addAttribute("product", product);
        return "store/product-detail";
    }

    @PostMapping("/cart/add")
    public String addToCart(@RequestParam Long variantId,
                            @RequestParam(defaultValue = "1") int quantity,
                            @RequestParam(required = false) Long productId,
                            HttpSession session,
                            RedirectAttributes redirectAttributes) {
        try {
            cartService.addItem(session, variantId, quantity);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Added coffee beans to your bag. Review your order and confirm checkout below.");
            return "redirect:/store/cart";
        } catch (RoastCraftException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return productId != null ? "redirect:/store/products/" + productId : "redirect:/store/cart";
        }
    }

    @GetMapping("/cart")
    public String viewCart(HttpSession session, Model model) {
        List<CartItemDto> items = cartService.getItems(session);
        model.addAttribute("cartItems", items);
        model.addAttribute("cartSubtotal", cartService.getSubtotal(session));
        model.addAttribute("customers", customerService.findAll());
        if (!model.containsAttribute("checkoutForm")) {
            CheckoutForm form = new CheckoutForm();
            List<Customer> customers = customerService.findAll();
            if (!customers.isEmpty()) {
                form.setCustomerId(customers.get(0).getId());
                form.setShippingAddress(customers.get(0).getFormattedAddress());
            }
            model.addAttribute("checkoutForm", form);
        }
        return "store/cart";
    }

    @PostMapping("/cart/update")
    public String updateCartItem(@RequestParam Long variantId,
                                 @RequestParam int quantity,
                                 HttpSession session,
                                 RedirectAttributes redirectAttributes) {
        try {
            cartService.updateQuantity(session, variantId, quantity);
            redirectAttributes.addFlashAttribute("successMessage", "Cart updated.");
        } catch (RoastCraftException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/store/cart";
    }

    @PostMapping("/cart/remove")
    public String removeCartItem(@RequestParam Long variantId,
                                 HttpSession session,
                                 RedirectAttributes redirectAttributes) {
        cartService.removeItem(session, variantId);
        redirectAttributes.addFlashAttribute("successMessage", "Item removed from cart.");
        return "redirect:/store/cart";
    }

    @PostMapping("/checkout")
    public String checkout(@Valid @ModelAttribute("checkoutForm") CheckoutForm form,
                           BindingResult bindingResult,
                           HttpSession session,
                           Model model,
                           RedirectAttributes redirectAttributes) {
        List<CartItemDto> items = cartService.getItems(session);
        if (bindingResult.hasErrors()) {
            model.addAttribute("cartItems", items);
            model.addAttribute("cartSubtotal", cartService.getSubtotal(session));
            model.addAttribute("customers", customerService.findAll());
            return "store/cart";
        }
        try {
            Order order = orderService.placeOrderFromCart(
                    form.getCustomerId(), form.getShippingAddress(), form.getNotes(), items);
            cartService.clear(session);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Order " + order.getOrderNumber() + " placed successfully!");
            return "redirect:/store/orders/" + order.getId() + "/receipt";
        } catch (RoastCraftException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("cartItems", items);
            model.addAttribute("cartSubtotal", cartService.getSubtotal(session));
            model.addAttribute("customers", customerService.findAll());
            return "store/cart";
        }
    }

    @GetMapping("/orders/{id}/receipt")
    public String orderReceipt(@PathVariable Long id, Model model) {
        model.addAttribute("order", orderService.findByIdWithDetails(id));
        return "store/receipt";
    }
}
