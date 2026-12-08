package org.kata.store.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.kata.store.domain.User;
import org.kata.store.repository.UserRepository;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    private UserService userService;

    @BeforeEach
    void setUp() {
        userService = new UserService(userRepository);
    }

    @Test
    void shouldSaveNewUser() {
        // Arrange
        long id = 1L;
        String name = "Ana";
        String surname = "García";

        // Act
        userService.register(id, name, surname);

        // Assert
        verify(userRepository).save(new User(id, name, surname));
    }

    @Test
    void shouldRejectUserWithDuplicatedId() {
        // Arrange
        long id = 1L;
        when(userRepository.existsById(id)).thenReturn(true);

        // Act
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> userService.register(id, "Ana", "García"));

        // Assert
        assertEquals("User with id 1 already exists", exception.getMessage());
    }

    @Test
    void shouldNotSaveUserWithDuplicatedId() {
        // Arrange
        long id = 1L;
        when(userRepository.existsById(id)).thenReturn(true);

        // Act
        assertThrows(IllegalArgumentException.class, () -> userService.register(id, "Ana", "García"));

        // Assert
        verify(userRepository, never()).save(any());
    }
}
