package com.mckl.roastcraft.repository;

import com.mckl.roastcraft.model.GrindOption;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface GrindOptionRepository extends JpaRepository<GrindOption, Long> {
    List<GrindOption> findAllByOrderByNameAsc();

    Optional<GrindOption> findByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);
}
