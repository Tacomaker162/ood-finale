package com.mckl.roastcraft.repository;

import com.mckl.roastcraft.model.Product;
import com.mckl.roastcraft.model.enums.RoastLevel;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA repository for coffee bean {@link Product} master records.
 * Uses {@code JOIN FETCH} in catalog/storefront queries so variants, bag sizes, and
 * grind options are ready during Thymeleaf rendering outside the transaction.
 */
public interface ProductRepository extends JpaRepository<Product, Long> {

    /** Loads every product with its category and variants for the admin catalog list. */
    @Query("""
        SELECT DISTINCT p FROM Product p
        LEFT JOIN FETCH p.category
        LEFT JOIN FETCH p.variants v
        LEFT JOIN FETCH v.bagSize
        LEFT JOIN FETCH v.grindOption
        ORDER BY p.name ASC
        """)
    List<Product> findAllWithDetails();

    /**
     * Queries active products for the public storefront using optional filters
     * (category, roast level, and keyword across name, origin, or tasting notes).
     */
    @Query("""
        SELECT DISTINCT p FROM Product p
        LEFT JOIN FETCH p.category
        LEFT JOIN FETCH p.variants v
        LEFT JOIN FETCH v.bagSize
        LEFT JOIN FETCH v.grindOption
        WHERE p.active = true
          AND (:categoryId IS NULL OR p.category.id = :categoryId)
          AND (:roastLevel IS NULL OR p.roastLevel = :roastLevel)
          AND (:keyword IS NULL OR LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
               OR LOWER(p.originCountry) LIKE LOWER(CONCAT('%', :keyword, '%'))
               OR LOWER(p.tastingNotes) LIKE LOWER(CONCAT('%', :keyword, '%')))
        ORDER BY p.category.displayOrder ASC, p.name ASC
        """)
    List<Product> searchStorefront(
        @Param("categoryId") Long categoryId,
        @Param("roastLevel") RoastLevel roastLevel,
        @Param("keyword") String keyword
    );

    /** Fetches a single product alongside its category and all purchasable variants. */
    @Query("""
        SELECT DISTINCT p FROM Product p
        LEFT JOIN FETCH p.category
        LEFT JOIN FETCH p.variants v
        LEFT JOIN FETCH v.bagSize
        LEFT JOIN FETCH v.grindOption
        WHERE p.id = :id
        """)
    Optional<Product> findByIdWithDetails(@Param("id") Long id);

    /** Lists products within a category using an EntityGraph to prefetch the category. */
    @EntityGraph(attributePaths = {"category"})
    List<Product> findByCategoryId(Long categoryId);

    /** Guard check used before deleting a category. */
    boolean existsByCategoryId(Long categoryId);

    /** Case-insensitive lookup by master SKU for duplicate checks on creation. */
    Optional<Product> findBySkuIgnoreCase(String sku);

    /** Ensures no other product shares the same SKU when updating. */
    boolean existsBySkuIgnoreCaseAndIdNot(String sku, Long id);
}
