package com.mckl.roastcraft.repository;

import com.mckl.roastcraft.model.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
    boolean existsByVariantId(Long variantId);
}
