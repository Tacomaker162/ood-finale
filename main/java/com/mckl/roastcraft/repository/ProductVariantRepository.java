package com.mckl.roastcraft.repository;

import com.mckl.roastcraft.model.ProductVariant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA repository for {@link ProductVariant} SKUs, providing eager-fetch
 * catalog views, low-stock alerts, and composite uniqueness checks.
 */
public interface ProductVariantRepository extends JpaRepository<ProductVariant, Long> {

    /** Fetches all variants with product, category, bag size, and grind details sorted logically. */
    @Query("""
        SELECT v FROM ProductVariant v
        JOIN FETCH v.product p
        JOIN FETCH p.category
        JOIN FETCH v.bagSize b
        JOIN FETCH v.grindOption g
        ORDER BY p.name ASC, b.weightGrams ASC, g.name ASC
        """)
    List<ProductVariant> findAllWithDetails();

    /** Loads one variant with its full parent product and attribute associations. */
    @Query("""
        SELECT v FROM ProductVariant v
        JOIN FETCH v.product p
        JOIN FETCH p.category
        JOIN FETCH v.bagSize b
        JOIN FETCH v.grindOption g
        WHERE v.id = :id
        """)
    Optional<ProductVariant> findByIdWithDetails(@Param("id") Long id);

    /** Returns only available, active-product variants with positive stock for order dropdowns. */
    @Query("""
        SELECT v FROM ProductVariant v
        JOIN FETCH v.product p
        JOIN FETCH v.bagSize b
        JOIN FETCH v.grindOption g
        WHERE v.available = true AND p.active = true AND v.stockQuantity > 0
        ORDER BY p.name ASC, b.weightGrams ASC, g.name ASC
        """)
    List<ProductVariant> findAllPurchasable();

    /** Queries variants at or below the given stock threshold for dashboard restock alerts. */
    @Query("""
        SELECT v FROM ProductVariant v
        JOIN FETCH v.product p
        JOIN FETCH v.bagSize b
        JOIN FETCH v.grindOption g
        WHERE v.stockQuantity <= :threshold
        ORDER BY v.stockQuantity ASC, p.name ASC
        """)
    List<ProductVariant> findLowStockVariants(@Param("threshold") int threshold);

    /** Case-insensitive lookup by variant SKU for create duplicate validation. */
    Optional<ProductVariant> findByVariantSkuIgnoreCase(String variantSku);

    /** Checks SKU uniqueness during variant update while ignoring the record being edited. */
    boolean existsByVariantSkuIgnoreCaseAndIdNot(String variantSku, Long id);

    /** Ensures (product, bagSize, grindOption) combination is unique on creation. */
    boolean existsByProductIdAndBagSizeIdAndGrindOptionId(Long productId, Long bagSizeId, Long grindOptionId);

    /** Ensures (product, bagSize, grindOption) combination remains unique when updating. */
    boolean existsByProductIdAndBagSizeIdAndGrindOptionIdAndIdNot(
        Long productId, Long bagSizeId, Long grindOptionId, Long id
    );

    /** Referential-integrity check before deleting a parent Product. */
    boolean existsByProductId(Long productId);

    /** Referential-integrity check before deleting a BagSize. */
    boolean existsByBagSizeId(Long bagSizeId);

    /** Referential-integrity check before deleting a GrindOption. */
    boolean existsByGrindOptionId(Long grindOptionId);
}
