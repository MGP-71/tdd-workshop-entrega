package org.kata.store.domain;

public enum OrderStatus {
    DRAFT,
    PROCESSED,
    DISPATCHED,
    DELIVERED;

    public boolean canTransitionTo(OrderStatus target) {
        return target != null && target.ordinal() == ordinal() + 1;
    }
}
