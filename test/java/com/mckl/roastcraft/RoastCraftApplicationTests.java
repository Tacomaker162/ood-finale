package com.mckl.roastcraft;

import com.mckl.roastcraft.dto.CartItemDto;
import com.mckl.roastcraft.dto.OrderItemForm;
import com.mckl.roastcraft.dto.ProductForm;
import com.mckl.roastcraft.dto.VariantForm;
import com.mckl.roastcraft.exception.BusinessRuleException;
import com.mckl.roastcraft.exception.DuplicateResourceException;
import com.mckl.roastcraft.exception.InsufficientStockException;
import com.mckl.roastcraft.model.*;
import com.mckl.roastcraft.model.enums.LoyaltyTier;
import com.mckl.roastcraft.model.enums.OrderStatus;
import com.mckl.roastcraft.model.enums.RoastLevel;
import com.mckl.roastcraft.service.*;
import com.mckl.roastcraft.service.pricing.LoyaltyPricingStrategy;
import com.mckl.roastcraft.service.pricing.PricingContext;
import com.mckl.roastcraft.service.pricing.StandardPricingStrategy;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration test suite verifying polymorphic pricing strategies, end-to-end order &
 * stock lifecycle, domain validation constraints, MVC routing, and cart checkout redirects
 * against an isolated transactional H2 test database.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class RoastCraftApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private BagSizeService bagSizeService;

    @Autowired
    private GrindOptionService grindOptionService;

    @Autowired
    private ProductService productService;

    @Autowired
    private VariantService variantService;

    @Autowired
    private CustomerService customerService;

    @Autowired
    private OrderService orderService;

    @Autowired
    private PricingContext pricingContext;

    /** Verifies PricingContext dynamically selects Standard vs Loyalty strategy and discount rate. */
    @Test
    void pricingStrategyAppliesLoyaltyPolymorphically() {
        Customer standard = new Customer();
        standard.setLoyaltyTier(LoyaltyTier.STANDARD);

        Customer gold = new Customer();
        gold.setLoyaltyTier(LoyaltyTier.GOLD);

        assertThat(pricingContext.resolveStrategy(standard)).isInstanceOf(StandardPricingStrategy.class);
        assertThat(pricingContext.resolveStrategy(gold)).isInstanceOf(LoyaltyPricingStrategy.class);

        BigDecimal subtotal = new BigDecimal("200.00");
        assertThat(pricingContext.resolveStrategy(standard).calculateDiscount(subtotal, standard))
                .isEqualByComparingTo("0.00");
        assertThat(pricingContext.resolveStrategy(gold).calculateDiscount(subtotal, gold))
                .isEqualByComparingTo("20.00");
    }

    /** Tests full product/variant setup, order stock deduction, quantity adjustment, and cancellation rollback. */
    @Test
    void fullCrudAndOrderStockLifecycleWorks() {
        Category cat = categoryService.save(new Category("Micro Lots", "Experimental washed lots", 1));
        BagSize size = bagSizeService.save(new BagSize("250g", 250));
        GrindOption grind = grindOptionService.save(new GrindOption("Whole Bean", "Grinder"));

        ProductForm prodForm = new ProductForm();
        prodForm.setSku("BEAN-TST-01");
        prodForm.setName("Test Kenya AA");
        prodForm.setOriginCountry("Kenya");
        prodForm.setRoastLevel(RoastLevel.LIGHT);
        prodForm.setTastingNotes("Blackcurrant, Citrus");
        prodForm.setDescription("High-grown washed SL28 coffee beans from Nyeri.");
        prodForm.setCategoryId(cat.getId());
        prodForm.setActive(true);
        Product product = productService.saveFromForm(prodForm);

        VariantForm varForm = new VariantForm();
        varForm.setVariantSku("TST01-250-WB");
        varForm.setProductId(product.getId());
        varForm.setBagSizeId(size.getId());
        varForm.setGrindOptionId(grind.getId());
        varForm.setUnitPrice(new BigDecimal("50.00"));
        varForm.setStockQuantity(10);
        varForm.setAvailable(true);
        ProductVariant variant = variantService.saveFromForm(varForm);

        Customer customer = new Customer();
        customer.setFullName("Test Buyer");
        customer.setEmail("buyer@test.my");
        customer.setPhone("012-3334444");
        customer.setAddressLine("10 Jalan Ampang");
        customer.setCity("Kuala Lumpur");
        customer.setPostalCode("50450");
        customer.setLoyaltyTier(LoyaltyTier.GOLD);
        customer = customerService.save(customer);

        // Place order for 3 bags -> stock drops from 10 to 7, 10% Gold discount applies (150 -> 135)
        Order order = orderService.placeOrderFromCart(
                customer.getId(),
                customer.getFormattedAddress(),
                "Fresh roast",
                List.of(new CartItemDto(variant.getId(), product.getName(), variant.getVariantSku(),
                        size.getLabel(), grind.getName(), variant.getUnitPrice(), 3, 10))
        );

        assertThat(order.getTotalAmount()).isEqualByComparingTo("135.00");
        assertThat(order.getDiscountAmount()).isEqualByComparingTo("15.00");
        assertThat(variantService.findById(variant.getId()).getStockQuantity()).isEqualTo(7);

        // Update order item quantity from 3 -> 5 (stock drops from 7 to 5)
        Long itemId = order.getItems().get(0).getId();
        order = orderService.updateOrderItemQuantity(order.getId(), itemId, 5);
        assertThat(order.getTotalAmount()).isEqualByComparingTo("225.00");
        assertThat(variantService.findById(variant.getId()).getStockQuantity()).isEqualTo(5);

        // Cancel order -> stock restores back to 10
        order = orderService.updateOrderMetadata(order.getId(), OrderStatus.CANCELLED, order.getShippingAddress(), "Cancelled");
        assertThat(order.getStatus()).isEqualTo(OrderStatus.CANCELLED);
        assertThat(variantService.findById(variant.getId()).getStockQuantity()).isEqualTo(10);

        // Invalid transition from CANCELLED -> SHIPPED throws BusinessRuleException
        Long orderId = order.getId();
        String addr = order.getShippingAddress();
        assertThatThrownBy(() -> orderService.updateOrderMetadata(orderId, OrderStatus.SHIPPED, addr, ""))
                .isInstanceOf(BusinessRuleException.class);
    }

    /** Ensures duplicate names, overselling stock, and deleting referenced categories throw domain exceptions. */
    @Test
    void enforcesValidationAndDomainConstraints() {
        Category cat = categoryService.save(new Category("Espresso", "Daily espresso blends", 2));
        assertThatThrownBy(() -> categoryService.save(new Category("espresso", "Duplicate", 3)))
                .isInstanceOf(DuplicateResourceException.class);

        BagSize size = bagSizeService.save(new BagSize("500g", 500));
        GrindOption grind = grindOptionService.save(new GrindOption("Espresso", "Espresso Machine"));

        ProductForm pf = new ProductForm();
        pf.setSku("BEAN-DUP-01");
        pf.setName("House Blend");
        pf.setOriginCountry("Brazil");
        pf.setRoastLevel(RoastLevel.MEDIUM_DARK);
        pf.setTastingNotes("Cocoa, Nutty");
        pf.setDescription("Balanced Brazilian natural coffee blend.");
        pf.setCategoryId(cat.getId());
        Product prod = productService.saveFromForm(pf);

        VariantForm vf = new VariantForm();
        vf.setVariantSku("DUP-500-ES");
        vf.setProductId(prod.getId());
        vf.setBagSizeId(size.getId());
        vf.setGrindOptionId(grind.getId());
        vf.setUnitPrice(new BigDecimal("60.00"));
        vf.setStockQuantity(2);
        ProductVariant variant = variantService.saveFromForm(vf);

        // Insufficient stock check
        assertThatThrownBy(() -> variant.deductStock(5))
                .isInstanceOf(InsufficientStockException.class);

        // Deleting referenced category is blocked
        assertThatThrownBy(() -> categoryService.deleteById(cat.getId()))
                .isInstanceOf(BusinessRuleException.class);
    }

    /** Verifies storefront/admin GET endpoints render expected views, validation errors stay on form, and missing IDs return 404. */
    @Test
    void mvcEndpointsRenderAndValidateCorrectly() throws Exception {
        mockMvc.perform(get("/store"))
                .andExpect(status().isOk())
                .andExpect(view().name("store/catalog"));

        mockMvc.perform(get("/store/cart"))
                .andExpect(status().isOk())
                .andExpect(view().name("store/cart"));

        mockMvc.perform(get("/admin"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/dashboard"));

        mockMvc.perform(get("/admin/categories"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/categories/list"));

        mockMvc.perform(get("/admin/products"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/products/list"));

        mockMvc.perform(get("/admin/products/new"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/products/form"));

        mockMvc.perform(get("/admin/variants"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/variants/list"));

        mockMvc.perform(get("/admin/variants/new"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/variants/form"));

        mockMvc.perform(get("/admin/attributes"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/attributes/index"));

        mockMvc.perform(get("/admin/customers"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/customers/list"));

        mockMvc.perform(get("/admin/customers/new"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/customers/form"));

        mockMvc.perform(get("/admin/orders"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/orders/list"));

        mockMvc.perform(get("/admin/orders/new"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/orders/new"));

        mockMvc.perform(post("/admin/categories/save")
                        .param("name", "")
                        .param("description", "bad")
                        .param("displayOrder", "-1"))
                .andExpect(status().isOk())
                .andExpect(model().hasErrors())
                .andExpect(view().name("admin/categories/form"));

        // Non-existent resource returns friendly 404 page
        mockMvc.perform(get("/admin/orders/999999"))
                .andExpect(status().isNotFound())
                .andExpect(view().name("error/error"));
    }

    /** Confirms category display-order normalization (moveToOrder/shiftOrder) and store add-to-cart redirect to checkout. */
    @Test
    void categoryOrderSwitchesAutoSortAndAddToCartGoesToCheckout() throws Exception {
        Category c1 = categoryService.save(new Category("Origin Lots", "High-elevation micro-lots", 1));
        Category c2 = categoryService.save(new Category("House Blends", "Balanced espresso blends", 2));
        Category c3 = categoryService.save(new Category("Reserve Lots", "Competition rare lots", 3));

        // Move Reserve Lots (3) to position 1 -> auto-sorts 1..3
        categoryService.moveToOrder(c3.getId(), 1);
        List<Category> sorted = categoryService.findAll();
        assertThat(sorted).extracting(Category::getName)
                .containsExactly("Reserve Lots", "Origin Lots", "House Blends");
        assertThat(sorted).extracting(Category::getDisplayOrder)
                .containsExactly(1, 2, 3);

        // Shift Reserve Lots down by 1 -> swaps with Origin Lots
        categoryService.shiftOrder(c3.getId(), 1);
        assertThat(categoryService.findAll()).extracting(Category::getName)
                .containsExactly("Origin Lots", "Reserve Lots", "House Blends");

        // Adding coffee bean to bag redirects straight to checkout (/store/cart)
        BagSize size = bagSizeService.save(new BagSize("250g", 250));
        GrindOption grind = grindOptionService.save(new GrindOption("Whole Bean", "Grinder"));
        ProductForm pf = new ProductForm();
        pf.setSku("BEAN-CHK-01");
        pf.setName("Checkout Test Bean");
        pf.setOriginCountry("Kenya");
        pf.setRoastLevel(RoastLevel.LIGHT);
        pf.setTastingNotes("Citrus, Honey");
        pf.setDescription("Bright high-grown washed Kenyan coffee beans.");
        pf.setCategoryId(c1.getId());
        Product prod = productService.saveFromForm(pf);

        VariantForm vf = new VariantForm();
        vf.setVariantSku("CHK01-250-WB");
        vf.setProductId(prod.getId());
        vf.setBagSizeId(size.getId());
        vf.setGrindOptionId(grind.getId());
        vf.setUnitPrice(new BigDecimal("49.00"));
        vf.setStockQuantity(5);
        ProductVariant variant = variantService.saveFromForm(vf);

        mockMvc.perform(post("/store/cart/add")
                        .param("productId", prod.getId().toString())
                        .param("variantId", variant.getId().toString())
                        .param("quantity", "1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/store/cart"));

        // Edge-case guards: null unitPrice on CartItemDto, null status transition, invalid shipping length, and >500 line merge
        CartItemDto emptyPriceDto = new CartItemDto();
        assertThat(emptyPriceDto.getLineTotal()).isEqualByComparingTo("0");

        Order edgeOrder = orderService.placeOrderFromCart(
                customerService.save(createTestCustomer("edge@test.my")).getId(),
                "123 Jalan Edge Case, Kuala Lumpur",
                "",
                List.of(new CartItemDto(variant.getId(), prod.getName(), variant.getVariantSku(),
                        size.getLabel(), grind.getName(), variant.getUnitPrice(), 2, 5))
        );
        assertThatThrownBy(() -> edgeOrder.transitionStatus(null))
                .isInstanceOf(BusinessRuleException.class);
        assertThatThrownBy(() -> orderService.updateOrderMetadata(edgeOrder.getId(), OrderStatus.PAID, "abc", ""))
                .isInstanceOf(BusinessRuleException.class);

        // Simulate high stock to verify per-line 500 cap is enforced before stock deduction
        variant.setStockQuantity(1000);
        variantService.save(variant);
        OrderItemForm bigAdd = new OrderItemForm();
        bigAdd.setVariantId(variant.getId());
        bigAdd.setQuantity(499);
        assertThatThrownBy(() -> orderService.addOrIncrementOrderItem(edgeOrder.getId(), bigAdd))
                .isInstanceOf(BusinessRuleException.class);
        assertThat(variantService.findById(variant.getId()).getStockQuantity()).isEqualTo(1000);
    }

    private Customer createTestCustomer(String email) {
        Customer c = new Customer();
        c.setFullName("Edge Test User");
        c.setEmail(email);
        c.setPhone("012-9998888");
        c.setAddressLine("123 Jalan Edge Case");
        c.setCity("Kuala Lumpur");
        c.setPostalCode("50000");
        c.setLoyaltyTier(LoyaltyTier.STANDARD);
        return c;
    }
}
