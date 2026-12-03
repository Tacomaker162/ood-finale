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

@Controller
@RequestMapping("/admin/categories")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("categories", categoryService.findAll());
        return "admin/categories/list";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("category", new Category());
        model.addAttribute("pageTitle", "New Coffee Category");
        return "admin/categories/form";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("category", categoryService.findById(id));
        model.addAttribute("pageTitle", "Edit Category");
        return "admin/categories/form";
    }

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

    @PostMapping("/{id}/move-up")
    public String moveUp(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        categoryService.shiftOrder(id, -1);
        redirectAttributes.addFlashAttribute("successMessage", "Category order updated and sorted.");
        return "redirect:/admin/categories";
    }

    @PostMapping("/{id}/move-down")
    public String moveDown(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        categoryService.shiftOrder(id, 1);
        redirectAttributes.addFlashAttribute("successMessage", "Category order updated and sorted.");
        return "redirect:/admin/categories";
    }

    @PostMapping("/{id}/reorder")
    public String reorder(@PathVariable Long id,
                          @RequestParam int displayOrder,
                          RedirectAttributes redirectAttributes) {
        categoryService.moveToOrder(id, displayOrder);
        redirectAttributes.addFlashAttribute("successMessage", "Category order updated and auto-sorted.");
        return "redirect:/admin/categories";
    }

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
