package ru.practicum.shareit.booking.service;

import jakarta.validation.Valid;
import ru.practicum.shareit.booking.dto.BookingDto;
import ru.practicum.shareit.booking.model.BookingState;

import java.util.List;

public interface BookingService {
    BookingDto create(long userId, @Valid BookingDto newBooking, long itemId);

    BookingDto approve(long userId, long bookingId, boolean approved);

    BookingDto getById(long userId, long bookingId);

    List<BookingDto> getAllByBooker(long userId, BookingState state);

    List<BookingDto> getAllByOwner(long userId, BookingState state);
}
