package com.mckl.roastcraft.repository;

import com.mckl.roastcraft.model.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Spring Data JPA repository for {@link OrderItem} line entities.
 */
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
    /** Used as a referential-integrity guard before deleting a ProductVariant. */
    boolean existsByVariantId(Long variantId);
}
