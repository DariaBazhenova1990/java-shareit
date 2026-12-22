package ru.practicum.shareit.item.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.practicum.shareit.exceptions.NotFoundException;
import ru.practicum.shareit.item.ItemMapper;
import ru.practicum.shareit.item.dto.ItemDto;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.item.storage.ItemRepository;
import ru.practicum.shareit.user.model.User;
import ru.practicum.shareit.user.service.UserService;

import java.util.Collections;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ItemServiceImpl implements ItemService {
    private final ItemRepository itemRepository;
    private final UserService userService;

    @Override
    public ItemDto create(long userId, ItemDto newItem) {
        User owner = userService.checkUserExisted(userId);

        Item item = ItemMapper.mapToItem(newItem, owner, null);
        item.setOwner(owner);
        item = itemRepository.save(item);

        return ItemMapper.mapToItemDto(item);
    }

    @Override
    public ItemDto update(long userId, ItemDto itemUpdate) {
        userService.checkUserExisted(userId);
        Item existingItem = checkItemExisted(itemUpdate.getId());
        if (!isOwner(userId, existingItem)) {
            throw new NotFoundException(
                    "Пользователь с id = " + userId + " не является владельцем вещи с id = " + existingItem.getId()
            );
        }

        if (itemUpdate.getName() != null) {
            existingItem.setName(itemUpdate.getName());
        }
        if (itemUpdate.getDescription() != null) {
            existingItem.setDescription(itemUpdate.getDescription());
        }
        if (itemUpdate.getAvailable() != null) {
            existingItem.setAvailable(itemUpdate.getAvailable());
        }

        Item updatedItem = itemRepository.save(existingItem);
        return ItemMapper.mapToItemDto(updatedItem);
    }

    @Override
    public ItemDto getItemById(long userId, long id) {
        userService.checkUserExisted(userId);
        Item item = checkItemExisted(id);
        return ItemMapper.mapToItemDto(item);
    }

    @Override
    public List<ItemDto> getItems(long userId) {
        userService.checkUserExisted(userId);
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

    @Override
    public Item checkItemExisted(long id) {
        return itemRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Вещь с id = " + id + " не найдена"));
    }

    @Override
    public boolean isOwner(long userId, Item existingItem) {
        return existingItem.getOwner().getId() == userId;
    }

}