package com.mckl.roastcraft.repository;

import com.mckl.roastcraft.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
    List<Customer> findAllByOrderByFullNameAsc();

    @Query("""
        SELECT c FROM Customer c
        WHERE (:keyword IS NULL OR LOWER(c.fullName) LIKE LOWER(CONCAT('%', :keyword, '%'))
               OR LOWER(c.email) LIKE LOWER(CONCAT('%', :keyword, '%'))
               OR LOWER(c.city) LIKE LOWER(CONCAT('%', :keyword, '%')))
        ORDER BY c.fullName ASC
        """)
    List<Customer> search(@Param("keyword") String keyword);

    Optional<Customer> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);
}
