package com.mckl.roastcraft.service;

import com.mckl.roastcraft.model.BaseEntity;
import java.util.List;

/**
 * Generic CRUD service contract demonstrating interface abstraction and bounded type parameters.
 *
 * @param <T>  domain entity subtype extending {@link BaseEntity}
 * @param <ID> primary key type (typically {@link Long})
 */
public interface CrudService<T extends BaseEntity, ID> {
    /** Retrieves all persisted entities of type {@code T}. */
    List<T> findAll();

    /** Finds a single entity by ID or throws {@link com.mckl.roastcraft.exception.ResourceNotFoundException}. */
    T findById(ID id);

    /** Persists a new or updated entity after running domain validation rules. */
    T save(T entity);

    /** Deletes an entity by ID after verifying existence and referential constraints. */
    void deleteById(ID id);
}
