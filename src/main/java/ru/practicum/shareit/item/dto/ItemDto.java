package ru.practicum.shareit.item.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import ru.practicum.shareit.user.dto.Create;

@Data
public class ItemDto {
    long id;

    @NotBlank(groups = Create.class, message = "Имя не может быть пустым")
    String name;

    @NotBlank(groups = Create.class, message = "Описание не может быть пустым")
    String description;

    @NotNull(groups = Create.class, message = "Статус не может быть пустым")
    Boolean available;

    Long request;
}
