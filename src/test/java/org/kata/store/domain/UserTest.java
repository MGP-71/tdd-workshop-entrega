package org.kata.store.domain;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class UserTest {

    @Test
    void shouldCreateUserWithIdNameAndSurname() {
        // Arrange
        long id = 1L;
        String name = "Ana";
        String surname = "García";

        // Act
        User user = new User(id, name, surname);

        // Assert
        assertAll(
                () -> assertEquals(id, user.id()),
                () -> assertEquals(name, user.name()),
                () -> assertEquals(surname, user.surname()));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t"})
    void shouldRejectBlankName(String blankName) {
        // Arrange
        long id = 1L;
        String surname = "García";

        // Act
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> new User(id, blankName, surname));

        // Assert
        assertEquals("User name must not be blank", exception.getMessage());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t"})
    void shouldRejectBlankSurname(String blankSurname) {
        // Arrange
        long id = 1L;
        String name = "Ana";

        // Act
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> new User(id, name, blankSurname));

        // Assert
        assertEquals("User surname must not be blank", exception.getMessage());
    }
}
