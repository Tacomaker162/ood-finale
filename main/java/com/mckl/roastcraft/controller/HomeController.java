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
 * Serves the root storefront redirect and the Admin Management System KPI dashboard.
 */
@Controller
public class HomeController {

    private final ProductService productService;
    private final VariantService variantService;
    private final CategoryService categoryService;
    private final CustomerService customerService;
    private final OrderService orderService;

    /** Injects catalog, customer, and order services to aggregate dashboard metrics. */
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

    /** Redirects visitors landing on "/" directly to the public coffee storefront. */
    @GetMapping("/")
    public String home() {
        return "redirect:/store";
    }

    /**
     * Populates KPI summary cards, low-stock inventory warnings (<= 8 bags),
     * and the 6 most recent orders for the admin overview dashboard.
     */
    @GetMapping("/admin")
    public String adminDashboard(Model model) {
        List<Order> allOrders = orderService.findAll(null);
        List<ProductVariant> lowStock = variantService.findLowStock(8);
        // Count orders currently awaiting processing or in the roasting queue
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
