package com.mckl.roastcraft.repository;

import com.mckl.roastcraft.model.BagSize;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA repository for {@link BagSize} lookup records.
 */
public interface BagSizeRepository extends JpaRepository<BagSize, Long> {
    /** Returns all bag sizes ordered from smallest to largest gram weight. */
    List<BagSize> findAllByOrderByWeightGramsAsc();

    /** Finds a bag size by exact label ignoring case for duplicate detection. */
    Optional<BagSize> findByLabelIgnoreCase(String label);

    /** Checks if another bag size (excluding {@code id}) already uses the given label. */
    boolean existsByLabelIgnoreCaseAndIdNot(String label, Long id);
}
