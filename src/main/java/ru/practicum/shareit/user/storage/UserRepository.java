package ru.practicum.shareit.user.storage;

import ru.practicum.shareit.user.model.User;

import java.util.Optional;

public interface UserRepository {
    User create(User user);

    Optional<User> findById(long id);

    User update(User user);

    void delete(long id);

    boolean existsByEmail(String email);
}
