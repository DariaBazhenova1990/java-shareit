package ru.practicum.shareit.user.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.practicum.shareit.exceptions.NotFoundException;
import ru.practicum.shareit.user.UserMapper;
import ru.practicum.shareit.user.dto.UserDto;
import ru.practicum.shareit.user.model.User;
import ru.practicum.shareit.user.storage.UserRepository;

import java.util.Optional;

@Service
@RequiredArgsConstructor
class UserServiceImpl implements UserService {
    private final UserRepository userRepository;

    @Override
    public UserDto create(UserDto newUser) {
        User user = UserMapper.mapToUser(newUser);
        user = userRepository.create(user);
        return UserMapper.mapToUserDto(user);
    }

    @Override
    public UserDto getUserById(long id) {
        return userRepository.findById(id)
                .map(UserMapper::mapToUserDto)
                .orElseThrow(() -> new NotFoundException("Пользователь с id = " + id + " не найден"));
    }

    @Override
    public UserDto update(UserDto userUpdate) {
        long userId = userUpdate.getId();
        if (userRepository.findById(userId).isEmpty()) {
            throw new NotFoundException("Пользователь с id = " + userId + " не найден");
        }
        User user = userRepository.update(UserMapper.mapToUser(userUpdate));
        return UserMapper.mapToUserDto(user);
    }

    @Override
    public void delete(long id) {
        userRepository.delete(id);
    }
}
