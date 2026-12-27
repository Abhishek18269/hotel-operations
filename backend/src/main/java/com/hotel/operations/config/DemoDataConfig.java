package com.hotel.operations.config;

import com.hotel.operations.dto.Requests.GuestRequest;
import com.hotel.operations.dto.Requests.ReservationRequest;
import com.hotel.operations.dto.Requests.RoomRequest;
import com.hotel.operations.dto.Requests.RoomTypeRequest;
import com.hotel.operations.entity.BookingStatus;
import com.hotel.operations.entity.RoomStatus;
import com.hotel.operations.service.HotelService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Seeds the H2 development database with a usable hotel workspace once. */
@Configuration
@Profile("dev")
public class DemoDataConfig {
    @Bean
    CommandLineRunner seedDemoData(HotelService hotel) {
        return args -> {
            if (!hotel.roomTypes().isEmpty()) return;

            var standard = hotel.createRoomType(new RoomTypeRequest("Standard Queen", "Comfortable queen room with a workspace", new BigDecimal("2700.00"), 2));
            var deluxe = hotel.createRoomType(new RoomTypeRequest("Deluxe King", "King bed and city-view seating area", new BigDecimal("4200.00"), 2));
            var suite = hotel.createRoomType(new RoomTypeRequest("Family Suite", "Two-room suite for families and groups", new BigDecimal("6500.00"), 4));

            var room101 = hotel.createRoom(new RoomRequest("101", 1, standard.id(), RoomStatus.READY, true));
            var room102 = hotel.createRoom(new RoomRequest("102", 1, deluxe.id(), RoomStatus.READY, true));
            var room201 = hotel.createRoom(new RoomRequest("201", 2, suite.id(), RoomStatus.READY, true));
            hotel.createRoom(new RoomRequest("202", 2, deluxe.id(), RoomStatus.READY, true));

            var aarav = hotel.createGuest(new GuestRequest("GST-001", "Aarav Sharma", "+91 90000 00001", "aarav@example.test", "Mumbai", "Passport", "P-10001"));
            var maya = hotel.createGuest(new GuestRequest("GST-002", "Maya Iyer", "+91 90000 00002", "maya@example.test", "Bengaluru", "National ID", "ID-10002"));
            var today = LocalDate.now();

            var currentStay = hotel.createReservation(new ReservationRequest("RES-2001", aarav.id(), room102.id(), today.minusDays(1), today.plusDays(2), 2, BookingStatus.CONFIRMED));
            hotel.checkIn(currentStay.id());

            var completedStay = hotel.createReservation(new ReservationRequest("RES-2002", maya.id(), room201.id(), today.minusDays(4), today.minusDays(1), 3, BookingStatus.CONFIRMED));
            hotel.checkIn(completedStay.id());
            hotel.checkOut(completedStay.id());

            // Keep this ready room visible in the seeded inventory as well.
            hotel.room(room101.id());
        };
    }
}
