package ru.practicum.shareit.user.service;

import jakarta.validation.Valid;
import ru.practicum.shareit.user.dto.UserDto;
import ru.practicum.shareit.user.model.User;

public interface UserService {
    UserDto create(@Valid UserDto newUser);

    UserDto getUserById(long id);

    UserDto update(long id, @Valid UserDto userUpdate);

    void delete(Long id);

    User checkUserExisted(long userId);
}
