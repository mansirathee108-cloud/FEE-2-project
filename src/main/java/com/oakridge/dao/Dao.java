package com.oakridge.dao;

import java.util.List;

public interface Dao<T, ID> {
    T findById(ID id);
    List<T> findAll();
    T save(T entity);
    void update(T entity);
    void delete(ID id);
}