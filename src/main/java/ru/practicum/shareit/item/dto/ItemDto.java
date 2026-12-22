package ru.practicum.shareit.item.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import ru.practicum.shareit.booking.dto.BookingResponseDto;
import ru.practicum.shareit.item.dto.Create;

import java.util.ArrayList;
import java.util.List;

@Data
public class ItemDto {
    private long id;

    @NotBlank(groups = Create.class, message = "Имя не может быть пустым")
    private String name;

    @NotBlank(groups = Create.class, message = "Описание не может быть пустым")
    private String description;

    @NotNull(groups = Create.class, message = "Статус не может быть пустым")
    private Boolean available;

    private Long request;

    private List<CommentDto> comments = new ArrayList<>();

    private BookingResponseDto lastBooking;

    private BookingResponseDto nextBooking;

}
