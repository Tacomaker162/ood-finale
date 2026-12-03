package com.mckl.roastcraft.service;

import com.mckl.roastcraft.dto.VariantForm;
import com.mckl.roastcraft.exception.BusinessRuleException;
import com.mckl.roastcraft.exception.DuplicateResourceException;
import com.mckl.roastcraft.exception.ResourceNotFoundException;
import com.mckl.roastcraft.model.BagSize;
import com.mckl.roastcraft.model.GrindOption;
import com.mckl.roastcraft.model.Product;
import com.mckl.roastcraft.model.ProductVariant;
import com.mckl.roastcraft.repository.OrderItemRepository;
import com.mckl.roastcraft.repository.ProductVariantRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

/**
 * Service managing purchasable {@link ProductVariant} SKUs, joining parent products
 * with bag sizes and grind options while enforcing unique SKUs, unique attribute
 * combinations, and order-history delete protection.
 */
@Service
public class VariantService extends AbstractCrudService<ProductVariant, Long, ProductVariantRepository> {

    private final ProductService productService;
    private final BagSizeService bagSizeService;
    private final GrindOptionService grindOptionService;
    private final OrderItemRepository orderItemRepository;

    /** Injects related entity services and OrderItemRepository for integrity checks. */
    public VariantService(ProductVariantRepository repository,
                          ProductService productService,
                          BagSizeService bagSizeService,
                          GrindOptionService grindOptionService,
                          OrderItemRepository orderItemRepository) {
        super(repository);
        this.productService = productService;
        this.bagSizeService = bagSizeService;
        this.grindOptionService = grindOptionService;
        this.orderItemRepository = orderItemRepository;
    }

    /** Returns entity label for consistent 404 messages. */
    @Override
    protected String getEntityName() {
        return "Product Variant";
    }

    /** Eagerly loads all variants with product, category, bag size, and grind details. */
    @Override
    @Transactional(readOnly = true)
    public List<ProductVariant> findAll() {
        return repository.findAllWithDetails();
    }

    /** Fetches a single variant with all related associations eagerly initialized. */
    @Transactional(readOnly = true)
    public ProductVariant findByIdWithDetails(Long id) {
        return repository.findByIdWithDetails(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product Variant with ID " + id + " was not found."));
    }

    /** Lists only available, in-stock variants belonging to active products for order selectors. */
    @Transactional(readOnly = true)
    public List<ProductVariant> findAllPurchasable() {
        return repository.findAllPurchasable();
    }

    /** Finds variants whose stock quantity is at or below {@code threshold} for restock alerts. */
    @Transactional(readOnly = true)
    public List<ProductVariant> findLowStock(int threshold) {
        return repository.findLowStockVariants(threshold);
    }

    /**
     * Resolves parent product, bag size, and grind option entities from {@link VariantForm}
     * IDs and persists the created or updated variant after validation.
     */
    @Transactional
    public ProductVariant saveFromForm(VariantForm form) {
        ProductVariant variant = (form.getId() != null) ? findById(form.getId()) : new ProductVariant();
        Product product = productService.findById(form.getProductId());
        BagSize bagSize = bagSizeService.findById(form.getBagSizeId());
        GrindOption grindOption = grindOptionService.findById(form.getGrindOptionId());

        variant.setVariantSku(form.getVariantSku());
        variant.setProduct(product);
        variant.setBagSize(bagSize);
        variant.setGrindOption(grindOption);
        variant.setUnitPrice(form.getUnitPrice());
        variant.setStockQuantity(form.getStockQuantity());
        variant.setAvailable(form.isAvailable());

        return save(variant);
    }

    /**
     * Validates both unique {@code variantSku} and unique composite key
     * {@code (product, bagSize, grindOption)} prior to saving.
     */
    @Override
    protected void validateBeforeSave(ProductVariant variant) {
        boolean dupSku = (variant.getId() == null)
                ? repository.findByVariantSkuIgnoreCase(variant.getVariantSku()).isPresent()
                : repository.existsByVariantSkuIgnoreCaseAndIdNot(variant.getVariantSku(), variant.getId());
        if (dupSku) {
            throw new DuplicateResourceException(
                    "Variant SKU '" + variant.getVariantSku() + "' already exists.");
        }

        // Guard against duplicate configurations for the same product + size + grind
        Long prodId = variant.getProduct().getId();
        Long sizeId = variant.getBagSize().getId();
        Long grindId = variant.getGrindOption().getId();
        boolean dupCombo = (variant.getId() == null)
                ? repository.existsByProductIdAndBagSizeIdAndGrindOptionId(prodId, sizeId, grindId)
                : repository.existsByProductIdAndBagSizeIdAndGrindOptionIdAndIdNot(prodId, sizeId, grindId, variant.getId());
        if (dupCombo) {
            throw new DuplicateResourceException(
                    "This coffee product already has a variant for that exact bag size and grind option.");
        }
    }

    /** Prevents deleting variants that appear on historical order lines. */
    @Override
    protected void validateBeforeDelete(Long id) {
        if (orderItemRepository.existsByVariantId(id)) {
            throw new BusinessRuleException(
                    "Cannot delete this variant because it appears in existing order history. Mark it unavailable instead.");
        }
    }
}
