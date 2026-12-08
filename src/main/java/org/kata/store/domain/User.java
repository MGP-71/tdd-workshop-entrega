package org.kata.store.domain;

public record User(long id, String name, String surname) {

    private static final String BLANK_NAME_MESSAGE = "User name must not be blank";
    private static final String BLANK_SURNAME_MESSAGE = "User surname must not be blank";

    public User {
        requireText(name, BLANK_NAME_MESSAGE);
        requireText(surname, BLANK_SURNAME_MESSAGE);
    }

    private static void requireText(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(message);
        }
    }
}
