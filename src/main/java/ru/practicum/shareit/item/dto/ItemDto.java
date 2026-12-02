package ru.practicum.shareit.item.dto;

import lombok.Data;
import ru.practicum.shareit.request.dto.ItemRequestDto;
import ru.practicum.shareit.user.dto.UserDto;

@Data
public class ItemDto {
    long id;
    String name;
    String description;
    Boolean available;
    UserDto owner;
    ItemRequestDto request;
}
