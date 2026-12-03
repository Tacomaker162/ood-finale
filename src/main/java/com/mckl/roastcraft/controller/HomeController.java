package com.mckl.roastcraft.controller;

import com.mckl.roastcraft.model.Order;
import com.mckl.roastcraft.model.ProductVariant;
import com.mckl.roastcraft.model.enums.OrderStatus;
import com.mckl.roastcraft.service.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

/**
 * Serves the storefront landing redirect and the Management System KPI dashboard.
 */
@Controller
public class HomeController {

    private final ProductService productService;
    private final VariantService variantService;
    private final CategoryService categoryService;
    private final CustomerService customerService;
    private final OrderService orderService;

    public HomeController(ProductService productService,
                          VariantService variantService,
                          CategoryService categoryService,
                          CustomerService customerService,
                          OrderService orderService) {
        this.productService = productService;
        this.variantService = variantService;
        this.categoryService = categoryService;
        this.customerService = customerService;
        this.orderService = orderService;
    }

    @GetMapping("/")
    public String home() {
        return "redirect:/store";
    }

    @GetMapping("/admin")
    public String adminDashboard(Model model) {
        List<Order> allOrders = orderService.findAll(null);
        List<ProductVariant> lowStock = variantService.findLowStock(8);
        long pendingCount = allOrders.stream()
                .filter(o -> o.getStatus() == OrderStatus.PENDING || o.getStatus() == OrderStatus.ROASTING)
                .count();

        model.addAttribute("totalProducts", productService.findAll().size());
        model.addAttribute("totalVariants", variantService.findAll().size());
        model.addAttribute("totalCategories", categoryService.findAll().size());
        model.addAttribute("totalCustomers", customerService.findAll().size());
        model.addAttribute("totalOrders", allOrders.size());
        model.addAttribute("pendingOrders", pendingCount);
        model.addAttribute("activeRevenue", orderService.getActiveRevenue());
        model.addAttribute("lowStockVariants", lowStock);
        model.addAttribute("recentOrders", allOrders.stream().limit(6).toList());
        return "admin/dashboard";
    }
}
