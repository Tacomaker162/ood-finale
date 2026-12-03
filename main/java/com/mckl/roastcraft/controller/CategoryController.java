package com.mckl.roastcraft.controller;

import com.mckl.roastcraft.exception.RoastCraftException;
import com.mckl.roastcraft.model.Category;
import com.mckl.roastcraft.service.CategoryService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Admin MVC controller for {@link Category} management, including CRUD forms,
 * one-click move up/down sorting, inline slot reordering, and guarded deletion.
 */
@Controller
@RequestMapping("/admin/categories")
public class CategoryController {

    private final CategoryService categoryService;

    /** Injects CategoryService for category queries and display-order management. */
    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    /** Displays all coffee categories sorted sequentially by display order. */
    @GetMapping
    public String list(Model model) {
        model.addAttribute("categories", categoryService.findAll());
        return "admin/categories/list";
    }

    /** Renders the blank category creation form. */
    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("category", new Category());
        model.addAttribute("pageTitle", "New Coffee Category");
        return "admin/categories/form";
    }

    /** Pre-populates the category form for editing an existing record. */
    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("category", categoryService.findById(id));
        model.addAttribute("pageTitle", "Edit Category");
        return "admin/categories/form";
    }

    /** Validates and saves a new or updated category, handling duplicate-name errors cleanly. */
    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("category") Category category,
                       BindingResult bindingResult,
                       Model model,
                       RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("pageTitle", category.getId() == null ? "New Coffee Category" : "Edit Category");
            return "admin/categories/form";
        }
        try {
            categoryService.save(category);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Category '" + category.getName() + "' saved successfully.");
            return "redirect:/admin/categories";
        } catch (RoastCraftException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("pageTitle", category.getId() == null ? "New Coffee Category" : "Edit Category");
            return "admin/categories/form";
        }
    }

    /** Shifts a category one position earlier in the sort order. */
    @PostMapping("/{id}/move-up")
    public String moveUp(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        categoryService.shiftOrder(id, -1);
        redirectAttributes.addFlashAttribute("successMessage", "Category order updated and sorted.");
        return "redirect:/admin/categories";
    }

    /** Shifts a category one position later in the sort order. */
    @PostMapping("/{id}/move-down")
    public String moveDown(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        categoryService.shiftOrder(id, 1);
        redirectAttributes.addFlashAttribute("successMessage", "Category order updated and sorted.");
        return "redirect:/admin/categories";
    }

    /** Moves a category directly to a requested 1-based display slot and re-numbers siblings. */
    @PostMapping("/{id}/reorder")
    public String reorder(@PathVariable Long id,
                          @RequestParam int displayOrder,
                          RedirectAttributes redirectAttributes) {
        categoryService.moveToOrder(id, displayOrder);
        redirectAttributes.addFlashAttribute("successMessage", "Category order updated and auto-sorted.");
        return "redirect:/admin/categories";
    }

    /** Attempts deletion and surfaces business-rule errors if products still use the category. */
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            categoryService.deleteById(id);
            redirectAttributes.addFlashAttribute("successMessage", "Category deleted successfully.");
        } catch (RoastCraftException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/categories";
    }
}
