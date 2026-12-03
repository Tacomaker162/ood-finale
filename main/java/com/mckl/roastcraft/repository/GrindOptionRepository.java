package com.mckl.roastcraft.repository;

import com.mckl.roastcraft.model.GrindOption;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA repository for {@link GrindOption} lookup records.
 */
public interface GrindOptionRepository extends JpaRepository<GrindOption, Long> {
    /** Lists all grind options alphabetically for dropdown selectors and admin tables. */
    List<GrindOption> findAllByOrderByNameAsc();

    /** Case-insensitive lookup by grind name for uniqueness validation. */
    Optional<GrindOption> findByNameIgnoreCase(String name);

    /** Checks if another grind option already uses {@code name} during updates. */
    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);
}
