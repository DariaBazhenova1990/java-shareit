package ru.practicum.shareit.item.service;

import jakarta.validation.Valid;
import ru.practicum.shareit.item.dto.ItemDto;

import java.util.List;

public interface ItemService {
    ItemDto create(long userId, @Valid ItemDto newItem);

    ItemDto update(long userId, @Valid ItemDto itemUpdate);

    ItemDto getItemById(long userId, long id);

    List<ItemDto> getItems(long userId);

    List<ItemDto> searchItems(String text);
}
