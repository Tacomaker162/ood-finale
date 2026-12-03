package com.mckl.roastcraft.repository;

import com.mckl.roastcraft.model.Order;
import com.mckl.roastcraft.model.enums.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA repository for {@link Order} aggregate roots, using {@code JOIN FETCH}
 * queries to avoid N+1 lazy loading issues when rendering order lists and receipts.
 */
public interface OrderRepository extends JpaRepository<Order, Long> {

    /**
     * Fetches orders with their customer, items, and nested variant/product/attribute graphs
     * eagerly loaded, optionally filtered by {@link OrderStatus}.
     */
    @Query("""
        SELECT DISTINCT o FROM Order o
        JOIN FETCH o.customer c
        LEFT JOIN FETCH o.items i
        LEFT JOIN FETCH i.variant v
        LEFT JOIN FETCH v.product
        LEFT JOIN FETCH v.bagSize
        LEFT JOIN FETCH v.grindOption
        WHERE (:status IS NULL OR o.status = :status)
        ORDER BY o.orderDate DESC, o.id DESC
        """)
    List<Order> findAllWithDetails(@Param("status") OrderStatus status);

    /**
     * Loads a single order with its complete customer and line-item graph for the detail view.
     */
    @Query("""
        SELECT DISTINCT o FROM Order o
        JOIN FETCH o.customer c
        LEFT JOIN FETCH o.items i
        LEFT JOIN FETCH i.variant v
        LEFT JOIN FETCH v.product
        LEFT JOIN FETCH v.bagSize
        LEFT JOIN FETCH v.grindOption
        WHERE o.id = :id
        """)
    Optional<Order> findByIdWithDetails(@Param("id") Long id);

    /** Referential-integrity check before allowing customer deletion. */
    boolean existsByCustomerId(Long customerId);

    /** Calculates total revenue across all non-cancelled orders for the admin dashboard. */
    @Query("SELECT COALESCE(SUM(o.totalAmount), 0) FROM Order o WHERE o.status <> 'CANCELLED'")
    BigDecimal sumActiveRevenue();
}
