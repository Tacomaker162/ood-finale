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
 * Customer-facing online coffee bean storefront handling catalog browsing/filtering,
 * product variant selection, session shopping cart actions, and checkout receipt flow.
 */
@Controller
@RequestMapping("/store")
public class StoreController {

    private final ProductService productService;
    private final CategoryService categoryService;
    private final CustomerService customerService;
    private final CartService cartService;
    private final OrderService orderService;

    /** Injects catalog, customer, cart, and order services for end-to-end shopping flows. */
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

    /** Renders the storefront catalog filtered optionally by category, roast level, and keyword. */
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

    /** Displays full origin details and interactive bag-size/grind selectors for one coffee lot. */
    @GetMapping("/products/{id}")
    public String productDetail(@PathVariable Long id, Model model) {
        Product product = productService.findByIdWithDetails(id);
        model.addAttribute("product", product);
        return "store/product-detail";
    }

    /** Adds a selected variant to the session cart and redirects to cart or back to product on error. */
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
            // Return to product page if called from product detail, otherwise fallback to cart
            return productId != null ? "redirect:/store/products/" + productId : "redirect:/store/cart";
        }
    }

    /** Displays current session cart items, subtotal, and pre-filled customer checkout form. */
    @GetMapping("/cart")
    public String viewCart(HttpSession session, Model model) {
        List<CartItemDto> items = cartService.getItems(session);
        model.addAttribute("cartItems", items);
        model.addAttribute("cartSubtotal", cartService.getSubtotal(session));
        model.addAttribute("customers", customerService.findAll());
        // Preserve previously submitted invalid form across validation/flash redirects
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

    /** Updates line quantity inside the session cart, validating against live inventory. */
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

    /** Removes a single variant entry from the user's session cart. */
    @PostMapping("/cart/remove")
    public String removeCartItem(@RequestParam Long variantId,
                                 HttpSession session,
                                 RedirectAttributes redirectAttributes) {
        cartService.removeItem(session, variantId);
        redirectAttributes.addFlashAttribute("successMessage", "Item removed from cart.");
        return "redirect:/store/cart";
    }

    /**
     * Validates checkout input, converts the session cart into a persisted Order via
     * {@link OrderService#placeOrderFromCart}, clears the cart, and shows the order receipt.
     */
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

    /** Renders the printable storefront receipt page for a newly placed order. */
    @GetMapping("/orders/{id}/receipt")
    public String orderReceipt(@PathVariable Long id, Model model) {
        model.addAttribute("order", orderService.findByIdWithDetails(id));
        return "store/receipt";
    }
}
