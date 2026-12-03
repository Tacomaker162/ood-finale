package com.mckl.roastcraft.controller;

import com.mckl.roastcraft.dto.VariantForm;
import com.mckl.roastcraft.exception.RoastCraftException;
import com.mckl.roastcraft.model.ProductVariant;
import com.mckl.roastcraft.service.BagSizeService;
import com.mckl.roastcraft.service.GrindOptionService;
import com.mckl.roastcraft.service.ProductService;
import com.mckl.roastcraft.service.VariantService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Admin MVC controller for managing {@link ProductVariant} SKUs (price, stock, bag size,
 * and grind option pairings).
 */
@Controller
@RequestMapping("/admin/variants")
public class VariantController {

    private final VariantService variantService;
    private final ProductService productService;
    private final BagSizeService bagSizeService;
    private final GrindOptionService grindOptionService;

    /** Injects variant and lookup services needed for form selects. */
    public VariantController(VariantService variantService,
                             ProductService productService,
                             BagSizeService bagSizeService,
                             GrindOptionService grindOptionService) {
        this.variantService = variantService;
        this.productService = productService;
        this.bagSizeService = bagSizeService;
        this.grindOptionService = grindOptionService;
    }

    /** Displays the full table of SKU variants, pricing, and inventory levels. */
    @GetMapping
    public String list(Model model) {
        model.addAttribute("variants", variantService.findAll());
        return "admin/variants/list";
    }

    /** Renders the variant creation form, optionally pre-selecting a parent product ID. */
    @GetMapping("/new")
    public String createForm(@RequestParam(required = false) Long productId, Model model) {
        VariantForm form = new VariantForm();
        form.setProductId(productId);
        model.addAttribute("variantForm", form);
        populateReferenceData(model, "Add Bag Size & Grind Variant");
        return "admin/variants/form";
    }

    /** Populates the edit form from an existing {@link ProductVariant}. */
    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        ProductVariant variant = variantService.findByIdWithDetails(id);
        model.addAttribute("variantForm", VariantForm.fromEntity(variant));
        populateReferenceData(model, "Edit Coffee Variant");
        return "admin/variants/form";
    }

    /** Validates and persists a variant SKU while surfacing duplicate SKU/combination errors. */
    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("variantForm") VariantForm form,
                       BindingResult bindingResult,
                       Model model,
                       RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            populateReferenceData(model, form.getId() == null ? "Add Bag Size & Grind Variant" : "Edit Coffee Variant");
            return "admin/variants/form";
        }
        try {
            ProductVariant saved = variantService.saveFromForm(form);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Variant '" + saved.getVariantSku() + "' saved successfully.");
            return "redirect:/admin/variants";
        } catch (RoastCraftException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            populateReferenceData(model, form.getId() == null ? "Add Bag Size & Grind Variant" : "Edit Coffee Variant");
            return "admin/variants/form";
        }
    }

    /** Deletes an unused variant or informs the admin if historical orders reference it. */
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            variantService.deleteById(id);
            redirectAttributes.addFlashAttribute("successMessage", "Variant deleted successfully.");
        } catch (RoastCraftException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/variants";
    }

    /** Loads products, bag sizes, and grind options into the form model. */
    private void populateReferenceData(Model model, String title) {
        model.addAttribute("pageTitle", title);
        model.addAttribute("products", productService.findAll());
        model.addAttribute("bagSizes", bagSizeService.findAll());
        model.addAttribute("grindOptions", grindOptionService.findAll());
    }
}
