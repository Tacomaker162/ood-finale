package com.mckl.roastcraft.repository;

import com.mckl.roastcraft.model.Order;
import com.mckl.roastcraft.model.enums.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {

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

    boolean existsByCustomerId(Long customerId);

    @Query("SELECT COALESCE(SUM(o.totalAmount), 0) FROM Order o WHERE o.status <> 'CANCELLED'")
    BigDecimal sumActiveRevenue();
}
