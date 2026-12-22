package ru.practicum.shareit.booking.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import ru.practicum.shareit.booking.model.BookingStatus;
import ru.practicum.shareit.item.dto.ItemDto;
import ru.practicum.shareit.user.dto.Create;
import ru.practicum.shareit.user.dto.UserDto;

import java.time.LocalDateTime;

@Data
public class BookingDto {
    private Long id;

    @NotNull(groups = Create.class, message = "Дата старта не может быть пустой")
    @FutureOrPresent(groups = Create.class, message = "Дата старта не может быть в прошлом")
    private LocalDateTime start;

    @NotNull(groups = Create.class, message = "Дата окончания не может быть пустой")
    @Future(groups = Create.class, message = "Дата окончания должна быть в будущем")
    private LocalDateTime end;

    @NotNull(groups = Create.class, message = "Бронируемая вещь не может быть пустой")
    private Long itemId;

    private ItemDto item;

    private UserDto booker;

    private BookingStatus status;
}
