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

@Controller
@RequestMapping("/admin/customers")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String keyword, Model model) {
        model.addAttribute("customers", customerService.search(keyword));
        model.addAttribute("keyword", keyword != null ? keyword : "");
        return "admin/customers/list";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("customer", new Customer());
        model.addAttribute("tiers", LoyaltyTier.values());
        model.addAttribute("pageTitle", "Register New Customer");
        return "admin/customers/form";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("customer", customerService.findById(id));
        model.addAttribute("tiers", LoyaltyTier.values());
        model.addAttribute("pageTitle", "Edit Customer Profile");
        return "admin/customers/form";
    }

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
