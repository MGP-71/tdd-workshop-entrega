package org.kata.store.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.kata.store.domain.Order;
import org.kata.store.domain.OrderStatus;
import org.kata.store.repository.OrderRepository;
import org.kata.store.repository.UserRepository;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    private static final long ORDER_ID = 5L;
    private static final long USER_ID = 1L;
    private static final BigDecimal PRICE = new BigDecimal("50.00");

    @Mock
    private UserRepository userRepository;

    @Mock
    private OrderRepository orderRepository;

    private OrderService orderService;

    @BeforeEach
    void setUp() {
        orderService = new OrderService(userRepository, orderRepository);
    }

    @Test
    void shouldCreateOrderInDraftForExistingUser() {
        // Arrange
        when(userRepository.existsById(USER_ID)).thenReturn(true);

        // Act
        Order order = orderService.createOrder(ORDER_ID, USER_ID, PRICE);

        // Assert
        assertNotNull(order);
        assertEquals(OrderStatus.DRAFT, order.status());
    }

    @Test
    void shouldSaveCreatedOrder() {
        // Arrange
        when(userRepository.existsById(USER_ID)).thenReturn(true);

        // Act
        Order order = orderService.createOrder(ORDER_ID, USER_ID, PRICE);

        // Assert
        verify(orderRepository).save(order);
    }

    @Test
    void shouldRejectOrderForUnknownUser() {
        // Arrange
        when(userRepository.existsById(USER_ID)).thenReturn(false);

        // Act
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> orderService.createOrder(ORDER_ID, USER_ID, PRICE));

        // Assert
        assertEquals("User with id 1 does not exist", exception.getMessage());
    }

    @Test
    void shouldNotSaveOrderWhenUserDoesNotExist() {
        // Arrange
        when(userRepository.existsById(USER_ID)).thenReturn(false);

        // Act
        assertThrows(IllegalArgumentException.class, () -> orderService.createOrder(ORDER_ID, USER_ID, PRICE));

        // Assert
        verify(orderRepository, never()).save(any());
    }

    @Test
    void shouldNotSaveOrderWithInvalidPrice() {
        // Arrange
        when(userRepository.existsById(USER_ID)).thenReturn(true);

        // Act
        assertThrows(IllegalArgumentException.class,
                () -> orderService.createOrder(ORDER_ID, USER_ID, BigDecimal.ZERO));

        // Assert
        verify(orderRepository, never()).save(any());
    }

    @Test
    void shouldAdvanceOrderToNextStatus() {
        // Arrange
        Order order = new Order(ORDER_ID, USER_ID, PRICE);
        when(orderRepository.findById(ORDER_ID)).thenReturn(Optional.of(order));

        // Act
        orderService.changeStatus(ORDER_ID, OrderStatus.PROCESSED);

        // Assert
        assertEquals(OrderStatus.PROCESSED, order.status());
    }

    @Test
    void shouldSaveOrderAfterStatusChange() {
        // Arrange
        Order order = new Order(ORDER_ID, USER_ID, PRICE);
        when(orderRepository.findById(ORDER_ID)).thenReturn(Optional.of(order));

        // Act
        orderService.changeStatus(ORDER_ID, OrderStatus.PROCESSED);

        // Assert
        verify(orderRepository).save(order);
    }

    @Test
    void shouldRejectStatusChangeForUnknownOrder() {
        // Arrange
        when(orderRepository.findById(ORDER_ID)).thenReturn(Optional.empty());

        // Act
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> orderService.changeStatus(ORDER_ID, OrderStatus.PROCESSED));

        // Assert
        assertEquals("Order with id 5 does not exist", exception.getMessage());
    }

    @Test
    void shouldNotSaveOrderWhenTransitionIsInvalid() {
        // Arrange
        Order order = new Order(ORDER_ID, USER_ID, PRICE);
        when(orderRepository.findById(ORDER_ID)).thenReturn(Optional.of(order));

        // Act
        assertThrows(IllegalStateException.class,
                () -> orderService.changeStatus(ORDER_ID, OrderStatus.DELIVERED));

        // Assert
        verify(orderRepository, never()).save(any());
    }
}
