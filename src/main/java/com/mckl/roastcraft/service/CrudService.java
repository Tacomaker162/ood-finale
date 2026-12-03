package com.mckl.roastcraft.service;

import com.mckl.roastcraft.model.BaseEntity;
import java.util.List;

/**
 * Generic CRUD service contract demonstrating interface abstraction and generics.
 */
public interface CrudService<T extends BaseEntity, ID> {
    List<T> findAll();

    T findById(ID id);

    T save(T entity);

    void deleteById(ID id);
}
