package ru.practicum.shareit.item.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.practicum.shareit.booking.dto.BookingResponseDto;
import ru.practicum.shareit.booking.model.Booking;
import ru.practicum.shareit.booking.model.BookingStatus;
import ru.practicum.shareit.booking.storage.BookingRepository;
import ru.practicum.shareit.exceptions.NotFoundException;
import ru.practicum.shareit.exceptions.ValidationException;
import ru.practicum.shareit.item.CommentMapper;
import ru.practicum.shareit.item.ItemMapper;
import ru.practicum.shareit.item.dto.CommentDto;
import ru.practicum.shareit.item.dto.ItemDto;
import ru.practicum.shareit.item.model.Comment;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.item.storage.CommentRepository;
import ru.practicum.shareit.item.storage.ItemRepository;
import ru.practicum.shareit.user.model.User;
import ru.practicum.shareit.user.service.UserService;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ItemServiceImpl implements ItemService {
    private final ItemRepository itemRepository;
    private final UserService userService;
    private final BookingRepository bookingRepository;
    private final CommentRepository commentRepository;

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

        ItemDto dto = ItemMapper.mapToItemDto(item);

        if (isOwner(userId, item)) {
            List<Booking> bookings = bookingRepository.findApprovedForItem(id);
            fillBookings(dto, bookings, LocalDateTime.now());
        }

        List<CommentDto> comments = commentRepository.findAllByItemId(id)
                .stream()
                .map(CommentMapper::mapToCommentDto)
                .toList();

        dto.setComments(comments);

        return dto;

    }

    @Override
    public List<ItemDto> getItems(long userId) {
        userService.checkUserExisted(userId);

        List<Item> items = itemRepository.findAllByOwnerId(userId);
        if (items.isEmpty()) {
            return Collections.emptyList();
        }

        List<Long> itemIds = items.stream()
                .map(Item::getId)
                .toList();

        Map<Long, List<Booking>> bookingsByItem = bookingRepository.findApprovedForItems(itemIds)
                .stream()
                .collect(Collectors.groupingBy(b -> b.getItem().getId()));

        Map<Long, List<CommentDto>> commentsByItem = commentRepository.findAllByItemIdIn(itemIds)
                .stream()
                .collect(Collectors.groupingBy(
                        c -> c.getItem().getId(),
                        Collectors.mapping(CommentMapper::mapToCommentDto, Collectors.toList())
                ));

        LocalDateTime now = LocalDateTime.now();

        return items.stream()
                .map(item -> {
                    ItemDto dto = ItemMapper.mapToItemDto(item);
                    fillBookings(dto, bookingsByItem.getOrDefault(item.getId(), List.of()), now);
                    dto.setComments(commentsByItem.getOrDefault(item.getId(), List.of()));
                    return dto;
                })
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

    @Override
    public CommentDto addComment(long userId, long itemId, CommentDto commentDto) {
        User author = userService.checkUserExisted(userId);
        Item item = checkItemExisted(itemId);

        LocalDateTime now = LocalDateTime.now();
        boolean hasCompletedBooking = bookingRepository.existsByItemIdAndBookerIdAndStatusAndEndBefore(
                itemId, userId, BookingStatus.APPROVED, now);

        if (!hasCompletedBooking) {
            throw new ValidationException("Оставить отзыв можно только после завершения подтвержденной аренды");
        }

        Comment comment = CommentMapper.mapToComment(commentDto, item, author, now);
        return CommentMapper.mapToCommentDto(commentRepository.save(comment));
    }

    private void fillBookings(ItemDto itemDto, List<Booking> approvedBookings, LocalDateTime now) {
        Booking last = approvedBookings.stream()
                .filter(b -> !b.getStart().isAfter(now))
                .max(Comparator.comparing(Booking::getStart))
                .orElse(null);

        Booking next = approvedBookings.stream()
                .filter(b -> b.getStart().isAfter(now))
                .min(Comparator.comparing(Booking::getStart))
                .orElse(null);

        if (last != null) {
            itemDto.setLastBooking(new BookingResponseDto(
                    last.getId(),
                    last.getBooker().getId(),
                    last.getStart(),
                    last.getEnd()
            ));
        }
        if (next != null) {
            itemDto.setNextBooking(new BookingResponseDto(
                    next.getId(),
                    next.getBooker().getId(),
                    next.getStart(),
                    next.getEnd()
            ));
        }
    }

}
