package com.hotel.operations.repository;
import com.hotel.operations.entity.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.*;
public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    boolean existsByReservationNumberIgnoreCase(String reservationNumber);
    long countByGuestId(Long guestId);
    long countByRoomId(Long roomId);
    @Query("select r from Reservation r where r.room.id = :roomId and r.bookingStatus in :statuses and r.checkInDate < :to and r.checkOutDate > :from and (:excludeId is null or r.id <> :excludeId)")
    List<Reservation> findOverlaps(@Param("roomId") Long roomId, @Param("from") LocalDate from, @Param("to") LocalDate to,
                                   @Param("statuses") Collection<BookingStatus> statuses, @Param("excludeId") Long excludeId);
    long countByBookingStatusIn(Collection<BookingStatus> statuses);
}
