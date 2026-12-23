package ru.practicum.shareit.booking.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.practicum.shareit.booking.BookingMapper;
import ru.practicum.shareit.booking.dto.BookingDto;
import ru.practicum.shareit.booking.model.Booking;
import ru.practicum.shareit.booking.model.BookingState;
import ru.practicum.shareit.booking.model.BookingStatus;
import ru.practicum.shareit.booking.storage.BookingRepository;
import ru.practicum.shareit.exceptions.NotFoundException;
import ru.practicum.shareit.exceptions.ValidationException;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.item.service.ItemService;
import ru.practicum.shareit.user.model.User;
import ru.practicum.shareit.user.service.UserService;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BookingServiceImpl implements BookingService {
    private final BookingRepository bookingRepository;
    private final UserService userService;
    private final ItemService itemService;

    @Override
    @Transactional
    public BookingDto create(long userId, BookingDto newBooking, long itemId) {
        Item item = itemService.checkItemExisted(itemId);
        User booker = userService.checkUserExisted(userId);
        boolean isOwner = itemService.isOwner(userId, item);

        if (!item.getAvailable()) {
            throw new ValidationException("Вещь недоступна для бронирования");
        }
        if (isOwner) {
            throw new NotFoundException("Владелец не может забронировать свою вещь");
        }
        if (!newBooking.getStart().isBefore(newBooking.getEnd())) {
            throw new ValidationException("Дата начала бронирования должна быть раньше даты окончания");
        }

        Booking booking = BookingMapper.mapToBooking(newBooking, item, booker);
        booking.setStatus(BookingStatus.WAITING);
        booking = bookingRepository.save(booking);

        return BookingMapper.mapToBookingDto(booking);
    }

    @Override
    @Transactional
    public BookingDto approve(long userId, long bookingId, boolean approved) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new NotFoundException("Бронирование с id=" + bookingId + " не найдено"));
        boolean isOwner = itemService.isOwner(userId, booking.getItem());

        if (!isOwner) {
            throw new ValidationException("Подтвердить или отклонить бронирование может только владелец вещи");
        }

        booking.setStatus(approved ? BookingStatus.APPROVED : BookingStatus.REJECTED);
        return BookingMapper.mapToBookingDto(bookingRepository.save(booking));
    }

    @Override
    public BookingDto getById(long userId, long bookingId) {
        userService.checkUserExisted(userId);
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new NotFoundException("Бронирование с id=" + bookingId + " не найдено"));

        boolean isBooker = booking.getBooker().getId().equals(userId);
        boolean isOwner = itemService.isOwner(userId, booking.getItem());
        if (!isBooker && !isOwner) {
            throw new NotFoundException("Просмотр доступен только автору бронирования или владельцу вещи");
        }

        return BookingMapper.mapToBookingDto(booking);
    }

    @Override
    public List<BookingDto> getAllByBooker(long userId, BookingState state) {
        userService.checkUserExisted(userId);

        return bookingRepository.findAllByBookerIdAndState(userId, state.name(), LocalDateTime.now())
                .stream()
                .map(BookingMapper::mapToBookingDto)
                .toList();
    }

    @Override
    public List<BookingDto> getAllByOwner(long userId, BookingState state) {
        userService.checkUserExisted(userId);

        return bookingRepository.findAllByOwnerIdAndState(userId, state.name(), LocalDateTime.now())
                .stream()
                .map(BookingMapper::mapToBookingDto)
                .toList();
    }
}
