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
 * Centralised MVC exception handler rendering user-friendly error pages
 * instead of raw stack traces on unexpected or business-rule errors.
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    private final CartService cartService;

    public GlobalExceptionHandler(CartService cartService) {
        this.cartService = cartService;
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handleNotFound(ResourceNotFoundException ex, HttpServletRequest request, Model model) {
        return renderError(404, "Record Not Found", ex.getMessage(), request, model);
    }

    @ExceptionHandler({BusinessRuleException.class, DuplicateResourceException.class, InsufficientStockException.class})
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String handleDomainError(RoastCraftException ex, HttpServletRequest request, Model model) {
        return renderError(400, "Action Could Not Be Completed", ex.getMessage(), request, model);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public String handleDatabaseConstraint(DataIntegrityViolationException ex, HttpServletRequest request, Model model) {
        return renderError(409, "Database Integrity Constraint",
                "This operation violates a database uniqueness or foreign-key constraint. Check for duplicate values or linked records.",
                request, model);
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public String handleUnexpected(Exception ex, HttpServletRequest request, Model model) {
        String message = ex.getMessage() != null ? ex.getMessage()
                : "An unexpected error occurred while processing your request.";
        return renderError(500, "Unexpected Application Error", message, request, model);
    }

    private String renderError(int statusCode, String title, String message,
                               HttpServletRequest request, Model model) {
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
