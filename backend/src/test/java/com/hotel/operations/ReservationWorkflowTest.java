package com.hotel.operations;

import com.hotel.operations.dto.Requests.*;
import com.hotel.operations.entity.*;
import com.hotel.operations.exception.BusinessRuleException;
import com.hotel.operations.service.HotelService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import java.math.BigDecimal;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:hotel;MODE=MySQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driverClassName=org.h2.Driver",
        "spring.datasource.username=sa", "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class ReservationWorkflowTest {
    @Autowired HotelService service;

    @Test void rejectsOverlapAndCreatesCleaningTaskOnCheckout() {
        var type = service.createRoomType(new RoomTypeRequest("Standard", "", new BigDecimal("100.00"), 2));
        var room = service.createRoom(new RoomRequest("101", 1, type.id(), RoomStatus.READY, true));
        var guest = service.createGuest(new GuestRequest("G-1", "Test Guest", null, "test@example.com", null, "Passport", "P-1"));
        LocalDate start = LocalDate.of(2027, 1, 10); LocalDate end = LocalDate.of(2027, 1, 13);
        var booking = service.createReservation(new ReservationRequest("R-1", guest.id(), room.id(), start, end, 2, BookingStatus.CONFIRMED));
        assertEquals(new BigDecimal("300.00"), booking.totalAmount());
        assertEquals(3, booking.nights());
        assertEquals(new BigDecimal("100.00"), booking.nightlyRate());
        assertThrows(BusinessRuleException.class, () -> service.createReservation(new ReservationRequest("R-2", guest.id(), room.id(), start.plusDays(1), end.plusDays(1), 1, BookingStatus.CONFIRMED)));
        service.checkIn(booking.id()); service.checkOut(booking.id());
        assertEquals(RoomStatus.CLEANING, service.room(room.id()).roomStatus());
        var task = service.tasks().get(0);
        service.updateTask(task.id(), new HousekeepingTaskRequest(room.id(), booking.id(), LocalDate.now(), TaskType.CLEANING, "Sam", TaskStatus.COMPLETED, "Done"));
        assertEquals(RoomStatus.READY, service.room(room.id()).roomStatus());
    }
}
