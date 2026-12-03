package com.mckl.roastcraft.controller;

import com.mckl.roastcraft.service.CartService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/**
 * Global {@code @ControllerAdvice} exposing shared navigation state and the live HTTP
 * session shopping cart badge count to every Thymeleaf view without repeating boilerplate
 * in individual controller methods.
 */
@ControllerAdvice
public class GlobalModelAttributes {

    private final CartService cartService;

    /** Injects CartService to read the current session's item count. */
    public GlobalModelAttributes(CartService cartService) {
        this.cartService = cartService;
    }

    /** Supplies the navbar cart counter badge on every rendered page. */
    @ModelAttribute("cartCount")
    public int cartCount(HttpSession session) {
        return cartService.getTotalQuantity(session);
    }

    /** Exposes the active request URI so navigation tabs can highlight the active route. */
    @ModelAttribute("currentUri")
    public String currentUri(HttpServletRequest request) {
        return request.getRequestURI();
    }
}
