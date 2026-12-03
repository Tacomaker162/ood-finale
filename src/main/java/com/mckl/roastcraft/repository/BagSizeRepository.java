package com.mckl.roastcraft.repository;

import com.mckl.roastcraft.model.BagSize;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface BagSizeRepository extends JpaRepository<BagSize, Long> {
    List<BagSize> findAllByOrderByWeightGramsAsc();

    Optional<BagSize> findByLabelIgnoreCase(String label);

    boolean existsByLabelIgnoreCaseAndIdNot(String label, Long id);
}
