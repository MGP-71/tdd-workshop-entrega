package org.kata.store.domain;

import java.math.BigDecimal;

public class Order {

    private static final String NON_POSITIVE_PRICE_MESSAGE = "Order price must be greater than zero";

    private final long id;
    private final long userId;
    private final BigDecimal price;
    private OrderStatus status;

    public Order(long id, long userId, BigDecimal price) {
        if (price == null || price.signum() <= 0) {
            throw new IllegalArgumentException(NON_POSITIVE_PRICE_MESSAGE);
        }
        this.id = id;
        this.userId = userId;
        this.price = price;
        this.status = OrderStatus.DRAFT;
    }

    public long id() {
        return id;
    }

    public long userId() {
        return userId;
    }

    public BigDecimal price() {
        return price;
    }

    public OrderStatus status() {
        return status;
    }

    public void changeStatusTo(OrderStatus target) {
        if (!status.canTransitionTo(target)) {
            throw new IllegalStateException("Cannot change order status from " + status + " to " + target);
        }
        status = target;
    }
}
