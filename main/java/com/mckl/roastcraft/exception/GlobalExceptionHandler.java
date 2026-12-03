package com.mckl.roastcraft.exception;

import com.mckl.roastcraft.service.CartService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Centralised Spring MVC exception handler ({@code @ControllerAdvice}) that intercepts
 * domain, database, and unexpected exceptions across all controllers and renders
 * the styled {@code error/error} view instead of raw stack traces.
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    private final CartService cartService;

    /** Injects CartService so the error layout navbar can still display the live cart badge. */
    public GlobalExceptionHandler(CartService cartService) {
        this.cartService = cartService;
    }

    /** Handles missing entity lookups with HTTP 404 Not Found. */
    @ExceptionHandler(ResourceNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handleNotFound(ResourceNotFoundException ex, HttpServletRequest request, Model model) {
        return renderError(404, "Record Not Found", ex.getMessage(), request, model);
    }

    /** Handles business rule violations, duplicate keys, and stock shortages with HTTP 400. */
    @ExceptionHandler({BusinessRuleException.class, DuplicateResourceException.class, InsufficientStockException.class})
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String handleDomainError(RoastCraftException ex, HttpServletRequest request, Model model) {
        return renderError(400, "Action Could Not Be Completed", ex.getMessage(), request, model);
    }

    /** Handles low-level SQL unique or foreign-key constraint errors with HTTP 409 Conflict. */
    @ExceptionHandler(DataIntegrityViolationException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public String handleDatabaseConstraint(DataIntegrityViolationException ex, HttpServletRequest request, Model model) {
        return renderError(409, "Database Integrity Constraint",
                "This operation violates a database uniqueness or foreign-key constraint. Check for duplicate values or linked records.",
                request, model);
    }

    /** Catch-all fallback handler returning HTTP 500 for unanticipated runtime failures. */
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public String handleUnexpected(Exception ex, HttpServletRequest request, Model model) {
        String message = ex.getMessage() != null ? ex.getMessage()
                : "An unexpected error occurred while processing your request.";
        return renderError(500, "Unexpected Application Error", message, request, model);
    }

    /** Populates shared navigation and error model attributes before rendering {@code error/error.html}. */
    private String renderError(int statusCode, String title, String message,
                               HttpServletRequest request, Model model) {
        // Avoid creating a brand-new HTTP session solely to render an error page
        HttpSession session = request.getSession(false);
        model.addAttribute("cartCount", session != null ? cartService.getTotalQuantity(session) : 0);
        model.addAttribute("currentUri", request.getRequestURI());
        model.addAttribute("statusCode", statusCode);
        model.addAttribute("errorTitle", title);
        model.addAttribute("errorMessage", message);
        model.addAttribute("requestPath", request.getRequestURI());
        return "error/error";
    }
}
