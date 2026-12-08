package org.kata.store.service;

import java.math.BigDecimal;

import org.kata.store.domain.Order;
import org.kata.store.domain.OrderStatus;
import org.kata.store.repository.OrderRepository;
import org.kata.store.repository.UserRepository;

public class OrderService {

    private static final String UNKNOWN_USER_MESSAGE = "User with id %d does not exist";
    private static final String UNKNOWN_ORDER_MESSAGE = "Order with id %d does not exist";

    private final UserRepository userRepository;
    private final OrderRepository orderRepository;

    public OrderService(UserRepository userRepository, OrderRepository orderRepository) {
        this.userRepository = userRepository;
        this.orderRepository = orderRepository;
    }

    public Order createOrder(long orderId, long userId, BigDecimal price) {
        requireExistingUser(userId);
        Order order = new Order(orderId, userId, price);
        orderRepository.save(order);
        return order;
    }

    public void changeStatus(long orderId, OrderStatus target) {
        Order order = findOrder(orderId);
        order.changeStatusTo(target);
        orderRepository.save(order);
    }

    private void requireExistingUser(long userId) {
        if (!userRepository.existsById(userId)) {
            throw new IllegalArgumentException(UNKNOWN_USER_MESSAGE.formatted(userId));
        }
    }

    private Order findOrder(long orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException(UNKNOWN_ORDER_MESSAGE.formatted(orderId)));
    }
}
