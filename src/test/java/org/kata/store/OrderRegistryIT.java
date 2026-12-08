package org.kata.store;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.kata.store.domain.OrderStatus;
import org.kata.store.repository.InMemoryOrderRepository;
import org.kata.store.repository.InMemoryUserRepository;
import org.kata.store.service.OrderService;
import org.kata.store.service.UserService;

class OrderRegistryIT {

    private static final long USER_ID = 1L;
    private static final long ORDER_ID = 5L;
    private static final BigDecimal PRICE = new BigDecimal("50.00");

    private InMemoryOrderRepository orderRepository;
    private UserService userService;
    private OrderService orderService;

    @BeforeEach
    void setUp() {
        InMemoryUserRepository userRepository = new InMemoryUserRepository();
        orderRepository = new InMemoryOrderRepository();
        userService = new UserService(userRepository);
        orderService = new OrderService(userRepository, orderRepository);
    }

    @Test
    void shouldTakeOrderFromDraftToDelivered() {
        // Arrange
        userService.register(USER_ID, "Ana", "García");
        orderService.createOrder(ORDER_ID, USER_ID, PRICE);

        // Act
        orderService.changeStatus(ORDER_ID, OrderStatus.PROCESSED);
        orderService.changeStatus(ORDER_ID, OrderStatus.DISPATCHED);
        orderService.changeStatus(ORDER_ID, OrderStatus.DELIVERED);

        // Assert
        assertEquals(OrderStatus.DELIVERED, orderRepository.findById(ORDER_ID).orElseThrow().status());
    }

    @Test
    void shouldRejectOrderForUnregisteredUser() {
        // Arrange
        long unregisteredUserId = 99L;

        // Act
        assertThrows(IllegalArgumentException.class,
                () -> orderService.createOrder(ORDER_ID, unregisteredUserId, PRICE));

        // Assert
        assertTrue(orderRepository.findById(ORDER_ID).isEmpty());
    }
}
