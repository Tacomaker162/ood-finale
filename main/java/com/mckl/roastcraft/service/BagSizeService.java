package com.mckl.roastcraft.service;

import com.mckl.roastcraft.exception.BusinessRuleException;
import com.mckl.roastcraft.exception.DuplicateResourceException;
import com.mckl.roastcraft.model.BagSize;
import com.mckl.roastcraft.repository.BagSizeRepository;
import com.mckl.roastcraft.repository.ProductVariantRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

/**
 * Service managing {@link BagSize} lookup records (e.g., 250g, 500g, 1kg) with
 * case-insensitive label uniqueness validation and foreign-key deletion protection.
 */
@Service
public class BagSizeService extends AbstractCrudService<BagSize, Long, BagSizeRepository> {

    private final ProductVariantRepository variantRepository;

    /** Injects BagSizeRepository and ProductVariantRepository for referential integrity checks. */
    public BagSizeService(BagSizeRepository repository, ProductVariantRepository variantRepository) {
        super(repository);
        this.variantRepository = variantRepository;
    }

    /** Returns entity name used in generic 404 messages. */
    @Override
    protected String getEntityName() {
        return "Bag Size";
    }

    /** Lists bag sizes ordered ascending by gram weight. */
    @Override
    @Transactional(readOnly = true)
    public List<BagSize> findAll() {
        return repository.findAllByOrderByWeightGramsAsc();
    }

    /** Prevents duplicate bag size labels regardless of letter casing. */
    @Override
    protected void validateBeforeSave(BagSize bagSize) {
        boolean duplicate = (bagSize.getId() == null)
                ? repository.findByLabelIgnoreCase(bagSize.getLabel()).isPresent()
                : repository.existsByLabelIgnoreCaseAndIdNot(bagSize.getLabel(), bagSize.getId());
        if (duplicate) {
            throw new DuplicateResourceException(
                    "Bag size '" + bagSize.getLabel() + "' already exists.");
        }
    }

    /** Blocks deletion if any ProductVariant currently references this bag size. */
    @Override
    protected void validateBeforeDelete(Long id) {
        if (variantRepository.existsByBagSizeId(id)) {
            throw new BusinessRuleException(
                    "Cannot delete this bag size because it is currently used by product variants.");
        }
    }
}
