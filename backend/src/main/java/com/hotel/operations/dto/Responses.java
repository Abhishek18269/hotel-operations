package com.hotel.operations.dto;

import com.hotel.operations.entity.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public final class Responses {
    private Responses() { }
    public record RoomTypeResponse(Long id, String typeName, String description, BigDecimal baseRate, Integer maxOccupancy) { }
    public record RoomResponse(Long id, String roomNumber, Integer floor, Long roomTypeId, String roomTypeName, RoomStatus roomStatus, boolean active) { }
    public record GuestResponse(Long id, String guestCode, String fullName, String phone, String email, String address, String identityType, String identityReference) { }
    public record ReservationResponse(Long id, String reservationNumber, Long guestId, String guestName, Long roomId, String roomNumber,
                                      LocalDate checkInDate, LocalDate checkOutDate, Integer guestCount, BookingStatus bookingStatus,
                                      BigDecimal nightlyRate, long nights, BigDecimal totalAmount) { }
    public record HousekeepingTaskResponse(Long id, Long roomId, String roomNumber, Long reservationId, String reservationNumber,
                                           LocalDate taskDate, TaskType taskType, String assignedTo, TaskStatus taskStatus, String remarks) { }
    public record DashboardResponse(long rooms, long readyRooms, long occupiedRooms, long cleaningRooms, long activeReservations,
                                    long pendingHousekeepingTasks, List<RoomResponse> roomsRequiringCleaning) { }
}
