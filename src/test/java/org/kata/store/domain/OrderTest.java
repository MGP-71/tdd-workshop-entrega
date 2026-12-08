package org.kata.store.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

class OrderTest {

    @Test
    void shouldStartInDraftStatus() {
        // Arrange
        long id = 1L;
        long userId = 1L;
        BigDecimal price = new BigDecimal("19.99");

        // Act
        Order order = new Order(id, userId, price);

        // Assert
        assertEquals(OrderStatus.DRAFT, order.status());
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "0.00", "-0.01", "-10"})
    void shouldRejectPriceLowerOrEqualThanZero(BigDecimal price) {
        // Arrange
        long id = 1L;
        long userId = 1L;

        // Act
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> new Order(id, userId, price));

        // Assert
        assertEquals("Order price must be greater than zero", exception.getMessage());
    }

    @ParameterizedTest
    @NullSource
    void shouldRejectMissingPrice(BigDecimal price) {
        // Arrange
        long id = 1L;
        long userId = 1L;

        // Act
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> new Order(id, userId, price));

        // Assert
        assertEquals("Order price must be greater than zero", exception.getMessage());
    }

    @ParameterizedTest
    @ValueSource(strings = {"0.01", "19.99", "100"})
    void shouldAcceptPositivePrice(BigDecimal price) {
        // Arrange
        long id = 1L;
        long userId = 1L;

        // Act
        Order order = new Order(id, userId, price);

        // Assert
        assertEquals(price, order.price());
    }

    @ParameterizedTest
    @CsvSource({"DRAFT, PROCESSED", "PROCESSED, DISPATCHED", "DISPATCHED, DELIVERED"})
    void shouldMoveToNextStatus(OrderStatus from, OrderStatus to) {
        // Arrange
        Order order = orderIn(from);

        // Act
        order.changeStatusTo(to);

        // Assert
        assertEquals(to, order.status());
    }

    @ParameterizedTest
    @CsvSource({"DRAFT, DISPATCHED", "DRAFT, DELIVERED", "PROCESSED, DELIVERED"})
    void shouldNotSkipStatus(OrderStatus from, OrderStatus to) {
        // Arrange
        Order order = orderIn(from);

        // Act
        IllegalStateException exception = assertThrows(IllegalStateException.class,
                () -> order.changeStatusTo(to));

        // Assert
        assertEquals("Cannot change order status from " + from + " to " + to, exception.getMessage());
    }

    @ParameterizedTest
    @CsvSource({"PROCESSED, DRAFT", "DISPATCHED, PROCESSED", "DISPATCHED, DRAFT"})
    void shouldNotGoBackToPreviousStatus(OrderStatus from, OrderStatus to) {
        // Arrange
        Order order = orderIn(from);

        // Act
        IllegalStateException exception = assertThrows(IllegalStateException.class,
                () -> order.changeStatusTo(to));

        // Assert
        assertEquals("Cannot change order status from " + from + " to " + to, exception.getMessage());
    }

    @ParameterizedTest
    @EnumSource(OrderStatus.class)
    void shouldNotChangeStatusWhenDelivered(OrderStatus target) {
        // Arrange
        Order order = orderIn(OrderStatus.DELIVERED);

        // Act
        IllegalStateException exception = assertThrows(IllegalStateException.class,
                () -> order.changeStatusTo(target));

        // Assert
        assertEquals("Cannot change order status from DELIVERED to " + target, exception.getMessage());
    }

    @ParameterizedTest
    @EnumSource(value = OrderStatus.class, names = {"DRAFT", "PROCESSED", "DISPATCHED"})
    void shouldNotStayInSameStatus(OrderStatus status) {
        // Arrange
        Order order = orderIn(status);

        // Act
        IllegalStateException exception = assertThrows(IllegalStateException.class,
                () -> order.changeStatusTo(status));

        // Assert
        assertEquals("Cannot change order status from " + status + " to " + status, exception.getMessage());
    }

    @Test
    void shouldRejectMissingTargetStatus() {
        // Arrange
        Order order = orderIn(OrderStatus.DRAFT);

        // Act
        IllegalStateException exception = assertThrows(IllegalStateException.class,
                () -> order.changeStatusTo(null));

        // Assert
        assertEquals("Cannot change order status from DRAFT to null", exception.getMessage());
    }

    @Test
    void shouldKeepStatusWhenTransitionIsRejected() {
        // Arrange
        Order order = orderIn(OrderStatus.DRAFT);

        // Act
        assertThrows(IllegalStateException.class, () -> order.changeStatusTo(OrderStatus.DELIVERED));

        // Assert
        assertEquals(OrderStatus.DRAFT, order.status());
    }

    private static Order orderIn(OrderStatus status) {
        Order order = new Order(1L, 1L, new BigDecimal("19.99"));
        OrderStatus[] statuses = OrderStatus.values();
        for (int next = 1; next <= status.ordinal(); next++) {
            order.changeStatusTo(statuses[next]);
        }
        return order;
    }
}
