package com.mckl.roastcraft.repository;

import com.mckl.roastcraft.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA repository for {@link Customer} accounts, supporting keyword search
 * and case-insensitive email uniqueness checks.
 */
public interface CustomerRepository extends JpaRepository<Customer, Long> {
    /** Lists all customers sorted alphabetically by full name. */
    List<Customer> findAllByOrderByFullNameAsc();

    /**
     * Filters customers by matching keyword against full name, email, or city;
     * when {@code keyword} is null, returns all customers sorted by name.
     */
    @Query("""
        SELECT c FROM Customer c
        WHERE (:keyword IS NULL OR LOWER(c.fullName) LIKE LOWER(CONCAT('%', :keyword, '%'))
               OR LOWER(c.email) LIKE LOWER(CONCAT('%', :keyword, '%'))
               OR LOWER(c.city) LIKE LOWER(CONCAT('%', :keyword, '%')))
        ORDER BY c.fullName ASC
        """)
    List<Customer> search(@Param("keyword") String keyword);

    /** Finds a customer by normalized email address for duplicate prevention. */
    Optional<Customer> findByEmailIgnoreCase(String email);

    /** Verifies no other customer record claims the same email during updates. */
    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);
}
