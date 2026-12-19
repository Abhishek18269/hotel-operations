package com.hotel.operations.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "reservations", uniqueConstraints = @UniqueConstraint(name = "uk_reservation_number", columnNames = "reservation_number"))
public class Reservation {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(name = "reservation_number", nullable = false, length = 30) private String reservationNumber;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "guest_id", nullable = false) private Guest guest;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "room_id", nullable = false) private Room room;
    @Column(name = "check_in_date", nullable = false) private LocalDate checkInDate;
    @Column(name = "check_out_date", nullable = false) private LocalDate checkOutDate;
    @Column(name = "guest_count", nullable = false) private Integer guestCount;
    @Enumerated(EnumType.STRING) @Column(name = "booking_status", nullable = false, length = 30) private BookingStatus bookingStatus = BookingStatus.CONFIRMED;
    @Column(name = "total_amount", nullable = false, precision = 12, scale = 2) private BigDecimal totalAmount;
    public Long getId() { return id; } public void setId(Long id) { this.id = id; }
    public String getReservationNumber() { return reservationNumber; } public void setReservationNumber(String reservationNumber) { this.reservationNumber = reservationNumber; }
    public Guest getGuest() { return guest; } public void setGuest(Guest guest) { this.guest = guest; }
    public Room getRoom() { return room; } public void setRoom(Room room) { this.room = room; }
    public LocalDate getCheckInDate() { return checkInDate; } public void setCheckInDate(LocalDate checkInDate) { this.checkInDate = checkInDate; }
    public LocalDate getCheckOutDate() { return checkOutDate; } public void setCheckOutDate(LocalDate checkOutDate) { this.checkOutDate = checkOutDate; }
    public Integer getGuestCount() { return guestCount; } public void setGuestCount(Integer guestCount) { this.guestCount = guestCount; }
    public BookingStatus getBookingStatus() { return bookingStatus; } public void setBookingStatus(BookingStatus bookingStatus) { this.bookingStatus = bookingStatus; }
    public BigDecimal getTotalAmount() { return totalAmount; } public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }
}
