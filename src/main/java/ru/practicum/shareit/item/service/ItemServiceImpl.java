package ru.practicum.shareit.item.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.practicum.shareit.exceptions.NotFoundException;
import ru.practicum.shareit.item.ItemMapper;
import ru.practicum.shareit.item.dto.ItemDto;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.item.storage.ItemRepository;
import ru.practicum.shareit.user.model.User;
import ru.practicum.shareit.user.storage.UserRepository;

import java.util.Collections;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ItemServiceImpl implements ItemService {
    private final ItemRepository itemRepository;
    private final UserRepository userRepository;

    @Override
    public ItemDto create(long userId, ItemDto newItem) {
        User owner = checkUserExisted(userId);

        Item item = ItemMapper.mapToItem(newItem, owner, null);
        item.setOwner(owner);
        item = itemRepository.create(item);

        return ItemMapper.mapToItemDto(item);
    }

    @Override
    public ItemDto update(long userId, ItemDto itemUpdate) {
        checkUserExisted(userId);
        System.out.println(itemRepository.findAllByOwnerId(userId));
        Item existingItem = checkItemExisted(itemUpdate.getId());
        checkItemOwner(userId, existingItem);

        existingItem.setName(itemUpdate.getName());
        existingItem.setDescription(itemUpdate.getDescription());
        existingItem.setAvailable(itemUpdate.getAvailable());

        Item updatedItem = itemRepository.update(existingItem);
        return ItemMapper.mapToItemDto(updatedItem);
    }

    @Override
    public ItemDto getItemById(long userId, long id) {
        checkUserExisted(userId);
        Item item = checkItemExisted(id);
        return ItemMapper.mapToItemDto(item);
    }

    @Override
    public List<ItemDto> getItems(long userId) {
        checkUserExisted(userId);
        return itemRepository.findAllByOwnerId(userId)
                .stream()
                .map(ItemMapper::mapToItemDto)
                .toList();
    }

    @Override
    public List<ItemDto> searchItems(String text) {
        if (text == null || text.isBlank()) return Collections.emptyList();
        text = text.toLowerCase();

        return itemRepository.search(text)
                .stream()
                .map(ItemMapper::mapToItemDto)
                .toList();
    }

    private User checkUserExisted(long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("Пользователь с id = " + userId + " не найден"));
    }

    private Item checkItemExisted(long id) {
        return itemRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Вещь с id = " + id + " не найдена"));
    }

    private void checkItemOwner(long userId, Item existingItem) {
        if (existingItem.getOwner().getId() != userId) {
            throw new NotFoundException(
                    "Пользователь с id = " + userId + " не является владельцем вещи с id = " + existingItem.getId()
            );
        }
    }

}
