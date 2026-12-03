package com.mckl.roastcraft.service;

import com.mckl.roastcraft.exception.BusinessRuleException;
import com.mckl.roastcraft.exception.DuplicateResourceException;
import com.mckl.roastcraft.model.Category;
import com.mckl.roastcraft.repository.CategoryRepository;
import com.mckl.roastcraft.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Service managing coffee {@link Category} entities, automatic sequential display-order
 * normalization (1..N), duplicate-name enforcement, and product reference protection.
 */
@Service
public class CategoryService extends AbstractCrudService<Category, Long, CategoryRepository> {

    private final ProductRepository productRepository;

    /** Injects CategoryRepository and ProductRepository for child product existence checks. */
    public CategoryService(CategoryRepository repository, ProductRepository productRepository) {
        super(repository);
        this.productRepository = productRepository;
    }

    /** Returns entity label for consistent 404 messages. */
    @Override
    protected String getEntityName() {
        return "Category";
    }

    /** Returns categories sorted by sequential display order, then name. */
    @Override
    @Transactional(readOnly = true)
    public List<Category> findAll() {
        return repository.findAllByOrderByDisplayOrderAscNameAsc();
    }

    /**
     * Saves a category and automatically normalizes display orders (1..N) across all categories
     * so switching a category's order immediately re-sorts the list without collisions.
     */
    @Override
    @Transactional
    public Category save(Category category) {
        int requestedOrder = category.getDisplayOrder() != null ? category.getDisplayOrder() : 1;

        Category saved = super.save(category);
        resequenceAfterMove(saved.getId(), requestedOrder);
        return findById(saved.getId());
    }

    /**
     * Moves a category to a 1-based target position and automatically shifts other categories.
     */
    @Transactional
    public void moveToOrder(Long id, int targetOrder) {
        findById(id);
        resequenceAfterMove(id, targetOrder);
    }

    /**
     * Moves a category one slot up or down (-1 or +1) and re-sorts all categories.
     */
    @Transactional
    public void shiftOrder(Long id, int delta) {
        List<Category> ordered = new ArrayList<>(repository.findAllByOrderByDisplayOrderAscNameAsc());
        int currentIndex = -1;
        for (int i = 0; i < ordered.size(); i++) {
            if (ordered.get(i).getId().equals(id)) {
                currentIndex = i;
                break;
            }
        }
        if (currentIndex < 0) {
            findById(id);
            return;
        }
        int newIndex = Math.max(0, Math.min(ordered.size() - 1, currentIndex + delta));
        if (newIndex == currentIndex) {
            return;
        }
        // Shift the element inside the ordered list and re-number positions 1..N
        Category moving = ordered.remove(currentIndex);
        ordered.add(newIndex, moving);
        applySequentialOrders(ordered);
    }

    /** Deletes a category and compacts remaining display orders so no gaps remain. */
    @Override
    @Transactional
    public void deleteById(Long id) {
        super.deleteById(id);
        List<Category> remaining = new ArrayList<>(repository.findAllByOrderByDisplayOrderAscNameAsc());
        applySequentialOrders(remaining);
    }

    /**
     * Removes {@code targetId} from the sorted list of remaining categories and inserts it at
     * the clamped 1-based {@code requestedOrder}, then rewrites sequential display orders.
     */
    private void resequenceAfterMove(Long targetId, int requestedOrder) {
        List<Category> others = new ArrayList<>(repository.findAllByOrderByDisplayOrderAscNameAsc());
        Category target = null;
        for (int i = 0; i < others.size(); i++) {
            if (others.get(i).getId().equals(targetId)) {
                target = others.remove(i);
                break;
            }
        }
        if (target == null) {
            return;
        }

        // Normalize existing others first so positions correspond cleanly to 1..N
        others.sort(Comparator
                .comparing((Category c) -> c.getDisplayOrder() != null ? c.getDisplayOrder() : Integer.MAX_VALUE)
                .thenComparing(Category::getName, String.CASE_INSENSITIVE_ORDER));

        int total = others.size() + 1;
        int clampedPosition;
        if (requestedOrder <= 1) {
            clampedPosition = 0;
        } else if (requestedOrder >= total) {
            clampedPosition = others.size();
        } else {
            // Place at the requested 1-based slot (converted to 0-based list index)
            clampedPosition = requestedOrder - 1;
        }

        others.add(clampedPosition, target);
        applySequentialOrders(others);
    }

    /** Persists contiguous 1-based {@code displayOrder} values only for categories that changed. */
    private void applySequentialOrders(List<Category> ordered) {
        for (int i = 0; i < ordered.size(); i++) {
            Category c = ordered.get(i);
            int seq = i + 1;
            if (!Integer.valueOf(seq).equals(c.getDisplayOrder())) {
                c.setDisplayOrder(seq);
                repository.save(c);
            }
        }
    }

    /** Enforces case-insensitive unique category names on create and edit. */
    @Override
    protected void validateBeforeSave(Category category) {
        boolean duplicate = (category.getId() == null)
                ? repository.findByNameIgnoreCase(category.getName()).isPresent()
                : repository.existsByNameIgnoreCaseAndIdNot(category.getName(), category.getId());
        if (duplicate) {
            throw new DuplicateResourceException(
                    "A category named '" + category.getName() + "' already exists.");
        }
    }

    /** Blocks deleting categories that currently contain coffee products. */
    @Override
    protected void validateBeforeDelete(Long id) {
        if (productRepository.existsByCategoryId(id)) {
            throw new BusinessRuleException(
                    "Cannot delete this category because one or more coffee products belong to it.");
        }
    }
}
