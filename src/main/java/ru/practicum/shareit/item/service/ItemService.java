package ru.practicum.shareit.item.service;

import jakarta.validation.Valid;
import ru.practicum.shareit.item.dto.CommentDto;
import ru.practicum.shareit.item.dto.ItemDto;
import ru.practicum.shareit.item.model.Item;

import java.util.List;

public interface ItemService {
    ItemDto create(long userId, @Valid ItemDto newItem);

    ItemDto update(long userId, @Valid ItemDto itemUpdate);

    ItemDto getItemById(long userId, long id);

    List<ItemDto> getItems(long userId);

    List<ItemDto> searchItems(String text);

    Item checkItemExisted(long itemId);

    boolean isOwner(long userId, Item existingItem);

    CommentDto addComment(long userId, long itemId, @Valid CommentDto commentDto);
}
