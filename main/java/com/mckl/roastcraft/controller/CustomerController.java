package com.mckl.roastcraft.controller;

import com.mckl.roastcraft.exception.RoastCraftException;
import com.mckl.roastcraft.model.Customer;
import com.mckl.roastcraft.model.enums.LoyaltyTier;
import com.mckl.roastcraft.service.CustomerService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Admin MVC controller for {@link Customer} directory search, registration, editing,
 * loyalty-tier assignment, and guarded deletion.
 */
@Controller
@RequestMapping("/admin/customers")
public class CustomerController {

    private final CustomerService customerService;

    /** Injects CustomerService for customer queries and persistence. */
    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    /** Lists customers, filtered optionally by search keyword (name, email, or city). */
    @GetMapping
    public String list(@RequestParam(required = false) String keyword, Model model) {
        model.addAttribute("customers", customerService.search(keyword));
        model.addAttribute("keyword", keyword != null ? keyword : "");
        return "admin/customers/list";
    }

    /** Opens the customer registration form preloaded with {@link LoyaltyTier} choices. */
    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("customer", new Customer());
        model.addAttribute("tiers", LoyaltyTier.values());
        model.addAttribute("pageTitle", "Register New Customer");
        return "admin/customers/form";
    }

    /** Loads an existing customer into the profile editor form. */
    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("customer", customerService.findById(id));
        model.addAttribute("tiers", LoyaltyTier.values());
        model.addAttribute("pageTitle", "Edit Customer Profile");
        return "admin/customers/form";
    }

    /** Validates and saves a customer profile while enforcing email uniqueness. */
    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("customer") Customer customer,
                       BindingResult bindingResult,
                       Model model,
                       RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("tiers", LoyaltyTier.values());
            model.addAttribute("pageTitle", customer.getId() == null ? "Register New Customer" : "Edit Customer Profile");
            return "admin/customers/form";
        }
        try {
            customerService.save(customer);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Customer '" + customer.getFullName() + "' saved successfully.");
            return "redirect:/admin/customers";
        } catch (RoastCraftException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("tiers", LoyaltyTier.values());
            model.addAttribute("pageTitle", customer.getId() == null ? "Register New Customer" : "Edit Customer Profile");
            return "admin/customers/form";
        }
    }

    /** Deletes a customer account unless historical orders depend on it. */
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            customerService.deleteById(id);
            redirectAttributes.addFlashAttribute("successMessage", "Customer deleted successfully.");
        } catch (RoastCraftException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/customers";
    }
}
