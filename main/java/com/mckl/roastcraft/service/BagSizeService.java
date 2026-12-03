package com.mckl.roastcraft.service;

import com.mckl.roastcraft.exception.BusinessRuleException;
import com.mckl.roastcraft.exception.DuplicateResourceException;
import com.mckl.roastcraft.model.BagSize;
import com.mckl.roastcraft.repository.BagSizeRepository;
import com.mckl.roastcraft.repository.ProductVariantRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class BagSizeService extends AbstractCrudService<BagSize, Long, BagSizeRepository> {

    private final ProductVariantRepository variantRepository;

    public BagSizeService(BagSizeRepository repository, ProductVariantRepository variantRepository) {
        super(repository);
        this.variantRepository = variantRepository;
    }

    @Override
    protected String getEntityName() {
        return "Bag Size";
    }

    @Override
    @Transactional(readOnly = true)
    public List<BagSize> findAll() {
        return repository.findAllByOrderByWeightGramsAsc();
    }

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

    @Override
    protected void validateBeforeDelete(Long id) {
        if (variantRepository.existsByBagSizeId(id)) {
            throw new BusinessRuleException(
                    "Cannot delete this bag size because it is currently used by product variants.");
        }
    }
}
