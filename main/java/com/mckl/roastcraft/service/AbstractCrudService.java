package com.mckl.roastcraft.service;

import com.mckl.roastcraft.exception.ResourceNotFoundException;
import com.mckl.roastcraft.model.BaseEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

/**
 * Template Method pattern base service encapsulating standard transactional CRUD persistence,
 * unified not-found error reporting, and overridable pre-save / pre-delete validation hooks.
 *
 * @param <T>  managed JPA entity type extending {@link BaseEntity}
 * @param <ID> entity primary key type
 * @param <R>  backing Spring Data {@link JpaRepository}
 */
public abstract class AbstractCrudService<T extends BaseEntity, ID, R extends JpaRepository<T, ID>>
        implements CrudService<T, ID> {

    /** Concrete Spring Data repository injected by subclasses. */
    protected final R repository;

    /** Constructs the service with its backing JPA repository. */
    protected AbstractCrudService(R repository) {
        this.repository = repository;
    }

    /** Returns a friendly entity label (e.g., "Product") for consistent 404 messages. */
    protected abstract String getEntityName();

    /** Optional template hook executed prior to {@link #save(BaseEntity)} for uniqueness checks. */
    protected void validateBeforeSave(T entity) {
        // Hook for subclasses to enforce uniqueness or business invariants
    }

    /** Optional template hook executed prior to {@link #deleteById(Object)} for FK/business guards. */
    protected void validateBeforeDelete(ID id) {
        // Hook for subclasses to prevent deleting referenced records
    }

    /** Lists all records inside a read-only transaction. */
    @Override
    @Transactional(readOnly = true)
    public List<T> findAll() {
        return repository.findAll();
    }

    /** Loads a record by primary key or throws a contextual {@link ResourceNotFoundException}. */
    @Override
    @Transactional(readOnly = true)
    public T findById(ID id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        getEntityName() + " with ID " + id + " was not found."));
    }

    /** Validates business invariants via {@link #validateBeforeSave(BaseEntity)} and persists. */
    @Override
    @Transactional
    public T save(T entity) {
        validateBeforeSave(entity);
        return repository.save(entity);
    }

    /** Verifies existence and delete preconditions before deleting inside a transaction. */
    @Override
    @Transactional
    public void deleteById(ID id) {
        // Ensure record exists first so missing IDs raise 404 consistently
        findById(id);
        validateBeforeDelete(id);
        repository.deleteById(id);
    }
}
