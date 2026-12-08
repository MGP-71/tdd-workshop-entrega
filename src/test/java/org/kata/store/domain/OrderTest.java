package org.kata.store.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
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
}
