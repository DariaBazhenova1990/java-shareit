package ru.practicum.shareit.item.storage;

import ru.practicum.shareit.item.model.Item;

import java.util.List;
import java.util.Optional;

public interface ItemRepository {
    Item create(Item item);

    Item update(Item existingItem);

    List<Item> findAllByOwnerId(long userId);

    List<Item> search(String text);

    Optional<Item> findById(long id);
}
