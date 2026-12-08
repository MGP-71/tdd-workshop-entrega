package org.kata.store.repository;

import java.util.Optional;

import org.kata.store.domain.Order;

public interface OrderRepository {

    void save(Order order);

    Optional<Order> findById(long id);
}
