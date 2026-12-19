package com.hotel.operations.dto;

import com.hotel.operations.entity.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

public final class Requests {
    private Requests() { }
    public record RoomTypeRequest(@NotBlank @Size(max = 80) String typeName, @Size(max = 500) String description,
                                  @NotNull @DecimalMin(value = "0.00", inclusive = false) BigDecimal baseRate,
                                  @NotNull @Min(1) @Max(20) Integer maxOccupancy) { }
    public record RoomRequest(@NotBlank @Size(max = 20) String roomNumber, @NotNull @Min(0) Integer floor,
                              @NotNull Long roomTypeId, @NotNull RoomStatus roomStatus, boolean active) { }
    public record GuestRequest(@NotBlank @Size(max = 30) String guestCode, @NotBlank @Size(max = 120) String fullName,
                               @Size(max = 30) String phone, @Email @Size(max = 120) String email, @Size(max = 300) String address,
                               @NotBlank @Size(max = 50) String identityType, @NotBlank @Size(max = 80) String identityReference) { }
    public record ReservationRequest(@NotBlank @Size(max = 30) String reservationNumber, @NotNull Long guestId, @NotNull Long roomId,
                                     @NotNull LocalDate checkInDate, @NotNull LocalDate checkOutDate, @NotNull @Min(1) Integer guestCount,
                                     BookingStatus bookingStatus, @NotNull @DecimalMin(value = "0.00") BigDecimal totalAmount) { }
    public record HousekeepingTaskRequest(@NotNull Long roomId, Long reservationId, @NotNull LocalDate taskDate,
                                          @NotNull TaskType taskType, @Size(max = 100) String assignedTo,
                                          @NotNull TaskStatus taskStatus, @Size(max = 500) String remarks) { }
}
