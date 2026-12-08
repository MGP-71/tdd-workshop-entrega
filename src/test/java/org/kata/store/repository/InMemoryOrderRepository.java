package org.kata.store.repository;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.kata.store.domain.Order;

public class InMemoryOrderRepository implements OrderRepository {

    private final Map<Long, Order> orders = new HashMap<>();

    @Override
    public void save(Order order) {
        orders.put(order.id(), order);
    }

    @Override
    public Optional<Order> findById(long id) {
        return Optional.ofNullable(orders.get(id));
    }
}
