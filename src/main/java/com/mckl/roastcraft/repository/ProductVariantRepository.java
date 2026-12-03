package com.mckl.roastcraft.repository;

import com.mckl.roastcraft.model.ProductVariant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface ProductVariantRepository extends JpaRepository<ProductVariant, Long> {

    @Query("""
        SELECT v FROM ProductVariant v
        JOIN FETCH v.product p
        JOIN FETCH p.category
        JOIN FETCH v.bagSize b
        JOIN FETCH v.grindOption g
        ORDER BY p.name ASC, b.weightGrams ASC, g.name ASC
        """)
    List<ProductVariant> findAllWithDetails();

    @Query("""
        SELECT v FROM ProductVariant v
        JOIN FETCH v.product p
        JOIN FETCH p.category
        JOIN FETCH v.bagSize b
        JOIN FETCH v.grindOption g
        WHERE v.id = :id
        """)
    Optional<ProductVariant> findByIdWithDetails(@Param("id") Long id);

    @Query("""
        SELECT v FROM ProductVariant v
        JOIN FETCH v.product p
        JOIN FETCH v.bagSize b
        JOIN FETCH v.grindOption g
        WHERE v.available = true AND p.active = true AND v.stockQuantity > 0
        ORDER BY p.name ASC, b.weightGrams ASC, g.name ASC
        """)
    List<ProductVariant> findAllPurchasable();

    @Query("""
        SELECT v FROM ProductVariant v
        JOIN FETCH v.product p
        JOIN FETCH v.bagSize b
        JOIN FETCH v.grindOption g
        WHERE v.stockQuantity <= :threshold
        ORDER BY v.stockQuantity ASC, p.name ASC
        """)
    List<ProductVariant> findLowStockVariants(@Param("threshold") int threshold);

    Optional<ProductVariant> findByVariantSkuIgnoreCase(String variantSku);

    boolean existsByVariantSkuIgnoreCaseAndIdNot(String variantSku, Long id);

    boolean existsByProductIdAndBagSizeIdAndGrindOptionId(Long productId, Long bagSizeId, Long grindOptionId);

    boolean existsByProductIdAndBagSizeIdAndGrindOptionIdAndIdNot(
        Long productId, Long bagSizeId, Long grindOptionId, Long id
    );

    boolean existsByProductId(Long productId);

    boolean existsByBagSizeId(Long bagSizeId);

    boolean existsByGrindOptionId(Long grindOptionId);
}
