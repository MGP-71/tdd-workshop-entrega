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

    private static final long ID = 1L;
    private static final String NAME = "Ana";
    private static final String SURNAME = "García";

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
        when(userRepository.existsById(ID)).thenReturn(false);

        // Act
        userService.register(ID, NAME, SURNAME);

        // Assert
        verify(userRepository).save(new User(ID, NAME, SURNAME));
    }

    @Test
    void shouldRejectUserWithDuplicatedId() {
        // Arrange
        when(userRepository.existsById(ID)).thenReturn(true);

        // Act
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> userService.register(ID, NAME, SURNAME));

        // Assert
        assertEquals("User with id 1 already exists", exception.getMessage());
    }

    @Test
    void shouldNotSaveUserWithDuplicatedId() {
        // Arrange
        when(userRepository.existsById(ID)).thenReturn(true);

        // Act
        assertThrows(IllegalArgumentException.class, () -> userService.register(ID, NAME, SURNAME));

        // Assert
        verify(userRepository, never()).save(any());
    }
}
