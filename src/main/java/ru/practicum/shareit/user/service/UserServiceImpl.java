package ru.practicum.shareit.user.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.practicum.shareit.exceptions.DuplicatedDataException;
import ru.practicum.shareit.exceptions.NotFoundException;
import ru.practicum.shareit.user.UserMapper;
import ru.practicum.shareit.user.dto.UserDto;
import ru.practicum.shareit.user.model.User;
import ru.practicum.shareit.user.storage.UserRepository;

@Service
@RequiredArgsConstructor
class UserServiceImpl implements UserService {
    private final UserRepository userRepository;

    @Override
    public UserDto create(UserDto newUser) {
        //validateUserEmail(newUser);
        User user = UserMapper.mapToUser(newUser);
        user = userRepository.save(user);
        return UserMapper.mapToUserDto(user);
    }

    @Override
    public UserDto getUserById(long id) {
        User user = findUserById(id);
        return UserMapper.mapToUserDto(user);
    }

    @Override
    public UserDto update(long id, UserDto userUpdate) {
        User existingUser = findUserById(id);

        String newEmail = userUpdate.getEmail();
        if (newEmail != null && !newEmail.isBlank()) {
            if (!newEmail.equalsIgnoreCase(existingUser.getEmail())) {
                //validateUserEmail(userUpdate);
            }
            existingUser.setEmail(newEmail);
        }

        String newName = userUpdate.getName();
        if (newName != null && !newName.isBlank()) {
            existingUser.setName(newName);
        }

        User updatedUser = userRepository.save(existingUser);
        return UserMapper.mapToUserDto(updatedUser);
    }

    @Override
    public void delete(Long id) {
        userRepository.deleteById(id);
    }

//    private void validateUserEmail(UserDto userDto) {
//        if (userRepository.existsByEmail(userDto.getEmail())) {
//            throw new DuplicatedDataException("Электронная почта " + userDto.getEmail() + " уже используется");
//        }
//    }

    private User findUserById(long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Пользователь с id = " + id + " не найден"));
    }

    @Override
    public User checkUserExisted(long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("Пользователь с id = " + userId + " не найден"));
    }
}
