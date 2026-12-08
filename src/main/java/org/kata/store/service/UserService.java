package org.kata.store.service;

import org.kata.store.domain.User;
import org.kata.store.repository.UserRepository;

public class UserService {

    private static final String DUPLICATED_USER_MESSAGE = "User with id %d already exists";

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public void register(long id, String name, String surname) {
        if (userRepository.existsById(id)) {
            throw new IllegalArgumentException(DUPLICATED_USER_MESSAGE.formatted(id));
        }
        userRepository.save(new User(id, name, surname));
    }
}
