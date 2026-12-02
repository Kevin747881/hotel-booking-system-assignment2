package com.cjlu.hotel.dao;

import java.util.List;
import java.util.Optional;

public interface Repository<T> {
    List<T> findAll();

    Optional<T> findById(String id);

    void save(T item);

    void update(T item);

    void delete(String id);
}
