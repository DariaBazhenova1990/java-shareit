package ru.practicum.shareit.user.storage;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.practicum.shareit.user.model.User;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
//    User create(User user);
//
//    Optional<User> findById(long id);
//
//    User update(User user);
//
//    void delete(long id);
//
//    boolean existsByEmail(String email);
}
