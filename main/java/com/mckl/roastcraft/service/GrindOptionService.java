package com.mckl.roastcraft.service;

import com.mckl.roastcraft.exception.BusinessRuleException;
import com.mckl.roastcraft.exception.DuplicateResourceException;
import com.mckl.roastcraft.model.GrindOption;
import com.mckl.roastcraft.repository.GrindOptionRepository;
import com.mckl.roastcraft.repository.ProductVariantRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

/**
 * Service managing {@link GrindOption} lookup records with duplicate-name validation
 * and deletion guards when referenced by existing product variants.
 */
@Service
public class GrindOptionService extends AbstractCrudService<GrindOption, Long, GrindOptionRepository> {

    private final ProductVariantRepository variantRepository;

    /** Injects GrindOptionRepository and ProductVariantRepository for dependency checks. */
    public GrindOptionService(GrindOptionRepository repository, ProductVariantRepository variantRepository) {
        super(repository);
        this.variantRepository = variantRepository;
    }

    /** Returns entity name used in generic 404 messages. */
    @Override
    protected String getEntityName() {
        return "Grind Option";
    }

    /** Lists all grind options sorted alphabetically by name. */
    @Override
    @Transactional(readOnly = true)
    public List<GrindOption> findAll() {
        return repository.findAllByOrderByNameAsc();
    }

    /** Enforces unique grind option names case-insensitively on create and update. */
    @Override
    protected void validateBeforeSave(GrindOption option) {
        boolean duplicate = (option.getId() == null)
                ? repository.findByNameIgnoreCase(option.getName()).isPresent()
                : repository.existsByNameIgnoreCaseAndIdNot(option.getName(), option.getId());
        if (duplicate) {
            throw new DuplicateResourceException(
                    "Grind option '" + option.getName() + "' already exists.");
        }
    }

    /** Prevents deleting grind options still linked to product variants. */
    @Override
    protected void validateBeforeDelete(Long id) {
        if (variantRepository.existsByGrindOptionId(id)) {
            throw new BusinessRuleException(
                    "Cannot delete this grind option because it is currently used by product variants.");
        }
    }
}
