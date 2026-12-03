package com.mckl.roastcraft.service;

import com.mckl.roastcraft.exception.ResourceNotFoundException;
import com.mckl.roastcraft.model.BaseEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

/**
 * Template-method base service encapsulating standard CRUD persistence,
 * not-found handling, and pre-save/pre-delete domain validation hooks.
 */
public abstract class AbstractCrudService<T extends BaseEntity, ID, R extends JpaRepository<T, ID>>
        implements CrudService<T, ID> {

    protected final R repository;

    protected AbstractCrudService(R repository) {
        this.repository = repository;
    }

    protected abstract String getEntityName();

    protected void validateBeforeSave(T entity) {
        // Hook for subclasses to enforce uniqueness or business invariants
    }

    protected void validateBeforeDelete(ID id) {
        // Hook for subclasses to prevent deleting referenced records
    }

    @Override
    @Transactional(readOnly = true)
    public List<T> findAll() {
        return repository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public T findById(ID id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        getEntityName() + " with ID " + id + " was not found."));
    }

    @Override
    @Transactional
    public T save(T entity) {
        validateBeforeSave(entity);
        return repository.save(entity);
    }

    @Override
    @Transactional
    public void deleteById(ID id) {
        findById(id);
        validateBeforeDelete(id);
        repository.deleteById(id);
    }
}
