package com.mckl.roastcraft.service;

import com.mckl.roastcraft.dto.ProductForm;
import com.mckl.roastcraft.exception.BusinessRuleException;
import com.mckl.roastcraft.exception.DuplicateResourceException;
import com.mckl.roastcraft.exception.ResourceNotFoundException;
import com.mckl.roastcraft.model.Category;
import com.mckl.roastcraft.model.Product;
import com.mckl.roastcraft.model.enums.RoastLevel;
import com.mckl.roastcraft.repository.ProductRepository;
import com.mckl.roastcraft.repository.ProductVariantRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class ProductService extends AbstractCrudService<Product, Long, ProductRepository> {

    private final CategoryService categoryService;
    private final ProductVariantRepository variantRepository;

    public ProductService(ProductRepository repository,
                          CategoryService categoryService,
                          ProductVariantRepository variantRepository) {
        super(repository);
        this.categoryService = categoryService;
        this.variantRepository = variantRepository;
    }

    @Override
    protected String getEntityName() {
        return "Coffee Product";
    }

    @Override
    @Transactional(readOnly = true)
    public List<Product> findAll() {
        return repository.findAllWithDetails();
    }

    @Transactional(readOnly = true)
    public List<Product> searchStorefront(Long categoryId, RoastLevel roastLevel, String keyword) {
        String cleanKeyword = (keyword != null && !keyword.trim().isEmpty()) ? keyword.trim() : null;
        return repository.searchStorefront(categoryId, roastLevel, cleanKeyword);
    }

    @Transactional(readOnly = true)
    public Product findByIdWithDetails(Long id) {
        return repository.findByIdWithDetails(id)
                .orElseThrow(() -> new ResourceNotFoundException("Coffee Product with ID " + id + " was not found."));
    }

    @Transactional
    public Product saveFromForm(ProductForm form) {
        Product product = (form.getId() != null) ? findById(form.getId()) : new Product();
        Category category = categoryService.findById(form.getCategoryId());

        product.setSku(form.getSku());
        product.setName(form.getName());
        product.setOriginCountry(form.getOriginCountry());
        product.setRoastLevel(form.getRoastLevel());
        product.setTastingNotes(form.getTastingNotes());
        product.setDescription(form.getDescription());
        product.setCategory(category);
        product.setActive(form.isActive());

        return save(product);
    }

    @Override
    protected void validateBeforeSave(Product product) {
        boolean duplicateSku = (product.getId() == null)
                ? repository.findBySkuIgnoreCase(product.getSku()).isPresent()
                : repository.existsBySkuIgnoreCaseAndIdNot(product.getSku(), product.getId());
        if (duplicateSku) {
            throw new DuplicateResourceException(
                    "Product SKU '" + product.getSku() + "' is already assigned to another bean.");
        }
    }

    @Override
    protected void validateBeforeDelete(Long id) {
        if (variantRepository.existsByProductId(id)) {
            throw new BusinessRuleException(
                    "Cannot delete this coffee product because it still has bag/grind variants. Delete its variants first or mark it inactive.");
        }
    }
}
