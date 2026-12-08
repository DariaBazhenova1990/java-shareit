package ru.practicum.shareit.user.service;

import jakarta.validation.Valid;
import ru.practicum.shareit.user.dto.UserDto;

public interface UserService {
    UserDto create(@Valid UserDto newUser);

    UserDto getUserById(long id);

    UserDto update(long id, @Valid UserDto userUpdate);

    void delete(long id);
}
