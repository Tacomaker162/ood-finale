package com.mckl.roastcraft.repository;

import com.mckl.roastcraft.model.Product;
import com.mckl.roastcraft.model.enums.RoastLevel;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {

    @Query("""
        SELECT DISTINCT p FROM Product p
        LEFT JOIN FETCH p.category
        LEFT JOIN FETCH p.variants v
        LEFT JOIN FETCH v.bagSize
        LEFT JOIN FETCH v.grindOption
        ORDER BY p.name ASC
        """)
    List<Product> findAllWithDetails();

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

    @Query("""
        SELECT DISTINCT p FROM Product p
        LEFT JOIN FETCH p.category
        LEFT JOIN FETCH p.variants v
        LEFT JOIN FETCH v.bagSize
        LEFT JOIN FETCH v.grindOption
        WHERE p.id = :id
        """)
    Optional<Product> findByIdWithDetails(@Param("id") Long id);

    @EntityGraph(attributePaths = {"category"})
    List<Product> findByCategoryId(Long categoryId);

    boolean existsByCategoryId(Long categoryId);

    Optional<Product> findBySkuIgnoreCase(String sku);

    boolean existsBySkuIgnoreCaseAndIdNot(String sku, Long id);
}
