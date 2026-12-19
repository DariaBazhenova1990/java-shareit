package ru.practicum.shareit.item.storage;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import ru.practicum.shareit.item.model.Item;

import java.util.List;
import java.util.Optional;

public interface ItemRepository extends JpaRepository<Item, Long> {
    //    Item create(Item item);
//
//    Item update(Item existingItem);
//
//    List<Item> findAllByOwnerId(long userId);
//
//    List<Item> search(String text);
//
//    Optional<Item> findById(long id);
    @Query(" select i from Item i " +
            "where upper(i.name) like upper(concat('%', ?1, '%')) " +
            " or upper(i.description) like upper(concat('%', ?1, '%'))")
    List<Item> search(String text);

    List<Item> findAllByOwnerId(Long ownerId);
}
