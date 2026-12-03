package com.mckl.roastcraft.controller;

import com.mckl.roastcraft.dto.ProductForm;
import com.mckl.roastcraft.exception.RoastCraftException;
import com.mckl.roastcraft.model.Product;
import com.mckl.roastcraft.model.enums.RoastLevel;
import com.mckl.roastcraft.service.CategoryService;
import com.mckl.roastcraft.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/products")
public class ProductController {

    private final ProductService productService;
    private final CategoryService categoryService;

    public ProductController(ProductService productService, CategoryService categoryService) {
        this.productService = productService;
        this.categoryService = categoryService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("products", productService.findAll());
        return "admin/products/list";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("productForm", new ProductForm());
        populateReferenceData(model, "Add Coffee Bean Product");
        return "admin/products/form";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        Product product = productService.findByIdWithDetails(id);
        model.addAttribute("productForm", ProductForm.fromEntity(product));
        populateReferenceData(model, "Edit Coffee Bean Product");
        return "admin/products/form";
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("productForm") ProductForm form,
                       BindingResult bindingResult,
                       Model model,
                       RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            populateReferenceData(model, form.getId() == null ? "Add Coffee Bean Product" : "Edit Coffee Bean Product");
            return "admin/products/form";
        }
        try {
            Product saved = productService.saveFromForm(form);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Coffee product '" + saved.getName() + "' saved successfully.");
            return "redirect:/admin/products";
        } catch (RoastCraftException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            populateReferenceData(model, form.getId() == null ? "Add Coffee Bean Product" : "Edit Coffee Bean Product");
            return "admin/products/form";
        }
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            productService.deleteById(id);
            redirectAttributes.addFlashAttribute("successMessage", "Coffee product deleted successfully.");
        } catch (RoastCraftException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/products";
    }

    private void populateReferenceData(Model model, String title) {
        model.addAttribute("pageTitle", title);
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("roastLevels", RoastLevel.values());
    }
}
