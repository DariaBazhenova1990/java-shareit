package ru.practicum.shareit.booking.storage;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.practicum.shareit.booking.model.Booking;
import ru.practicum.shareit.booking.model.BookingStatus;

import java.time.LocalDateTime;
import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    @Query("""
            SELECT b FROM Booking b
            JOIN FETCH b.item i
            JOIN FETCH b.booker u
            WHERE u.id = :bookerId
              AND (
                   :state = 'ALL'
                   OR (:state = 'CURRENT' AND b.start < :now AND b.end > :now)
                   OR (:state = 'PAST' AND b.end < :now)
                   OR (:state = 'FUTURE' AND b.start > :now)
                   OR (:state = 'WAITING' AND b.status = 'WAITING')
                   OR (:state = 'REJECTED' AND b.status = 'REJECTED')
              )
            ORDER BY b.start DESC
            """)
    List<Booking> findAllByBookerIdAndState(@Param("bookerId") Long bookerId,
                                            @Param("state") String state,
                                            @Param("now") LocalDateTime now);

    @Query("""
            SELECT b FROM Booking b
            JOIN FETCH b.item i
            JOIN FETCH b.booker u
            WHERE i.owner.id = :ownerId
              AND (
                   :state = 'ALL'
                   OR (:state = 'CURRENT' AND b.start < :now AND b.end > :now)
                   OR (:state = 'PAST' AND b.end < :now)
                   OR (:state = 'FUTURE' AND b.start > :now)
                   OR (:state = 'WAITING' AND b.status = 'WAITING')
                   OR (:state = 'REJECTED' AND b.status = 'REJECTED')
              )
            ORDER BY b.start DESC
            """)
    List<Booking> findAllByOwnerIdAndState(@Param("ownerId") Long ownerId,
                                           @Param("state") String state,
                                           @Param("now") LocalDateTime now);

    boolean existsByItemIdAndBookerIdAndStatusAndEndBefore(long itemId,
                                                           long userId,
                                                           BookingStatus bookingStatus,
                                                           LocalDateTime now);

    @Query("""
            SELECT b FROM Booking b
            JOIN FETCH b.booker
            WHERE b.item.id = :itemId
              AND b.status = ru.practicum.shareit.booking.model.BookingStatus.APPROVED
            ORDER BY b.start ASC
            """)
    List<Booking> findApprovedForItem(@Param("itemId") Long itemId);

    @Query("""
            SELECT b FROM Booking b
            JOIN FETCH b.booker
            WHERE b.item.id IN :itemIds
              AND b.status = ru.practicum.shareit.booking.model.BookingStatus.APPROVED
            ORDER BY b.start ASC
            """)
    List<Booking> findApprovedForItems(@Param("itemIds") List<Long> itemIds);
}
