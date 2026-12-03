package com.mckl.roastcraft.repository;

import com.mckl.roastcraft.model.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA repository for coffee bean {@link Category} entities.
 */
public interface CategoryRepository extends JpaRepository<Category, Long> {
    /** Lists categories sorted by UI display priority, then alphabetically by name. */
    List<Category> findAllByOrderByDisplayOrderAscNameAsc();

    /** Case-insensitive name lookup used to enforce unique category names. */
    Optional<Category> findByNameIgnoreCase(String name);

    /** Checks whether another category with a different ID already uses the given name. */
    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);
}
