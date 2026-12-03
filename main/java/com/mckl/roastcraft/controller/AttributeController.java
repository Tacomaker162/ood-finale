package com.mckl.roastcraft.controller;

import com.mckl.roastcraft.exception.RoastCraftException;
import com.mckl.roastcraft.model.BagSize;
import com.mckl.roastcraft.model.GrindOption;
import com.mckl.roastcraft.service.BagSizeService;
import com.mckl.roastcraft.service.GrindOptionService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Manages normalised lookup entities: Bag Sizes and Grind Options.
 */
@Controller
@RequestMapping("/admin/attributes")
public class AttributeController {

    private final BagSizeService bagSizeService;
    private final GrindOptionService grindOptionService;

    public AttributeController(BagSizeService bagSizeService, GrindOptionService grindOptionService) {
        this.bagSizeService = bagSizeService;
        this.grindOptionService = grindOptionService;
    }

    @GetMapping
    public String index(Model model) {
        model.addAttribute("bagSizes", bagSizeService.findAll());
        model.addAttribute("grindOptions", grindOptionService.findAll());
        if (!model.containsAttribute("bagSize")) {
            model.addAttribute("bagSize", new BagSize());
        }
        if (!model.containsAttribute("grindOption")) {
            model.addAttribute("grindOption", new GrindOption());
        }
        return "admin/attributes/index";
    }

    @PostMapping("/bag-sizes/save")
    public String saveBagSize(@Valid @ModelAttribute("bagSize") BagSize bagSize,
                              BindingResult bindingResult,
                              Model model,
                              RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("bagSizes", bagSizeService.findAll());
            model.addAttribute("grindOptions", grindOptionService.findAll());
            model.addAttribute("grindOption", new GrindOption());
            return "admin/attributes/index";
        }
        try {
            bagSizeService.save(bagSize);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Bag size '" + bagSize.getLabel() + "' saved.");
        } catch (RoastCraftException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/attributes";
    }

    @PostMapping("/bag-sizes/{id}/delete")
    public String deleteBagSize(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            bagSizeService.deleteById(id);
            redirectAttributes.addFlashAttribute("successMessage", "Bag size deleted.");
        } catch (RoastCraftException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/attributes";
    }

    @PostMapping("/grind-options/save")
    public String saveGrindOption(@Valid @ModelAttribute("grindOption") GrindOption grindOption,
                                  BindingResult bindingResult,
                                  Model model,
                                  RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("bagSizes", bagSizeService.findAll());
            model.addAttribute("grindOptions", grindOptionService.findAll());
            model.addAttribute("bagSize", new BagSize());
            return "admin/attributes/index";
        }
        try {
            grindOptionService.save(grindOption);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Grind option '" + grindOption.getName() + "' saved.");
        } catch (RoastCraftException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/attributes";
    }

    @PostMapping("/grind-options/{id}/delete")
    public String deleteGrindOption(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            grindOptionService.deleteById(id);
            redirectAttributes.addFlashAttribute("successMessage", "Grind option deleted.");
        } catch (RoastCraftException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/attributes";
    }
}
