package com.hotel.operations.service;

import com.hotel.operations.dto.Requests.*;
import com.hotel.operations.dto.Responses.*;
import com.hotel.operations.entity.*;
import com.hotel.operations.exception.*;
import com.hotel.operations.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import static java.util.stream.Collectors.toList;

@Service
@Transactional
public class HotelService {
    private static final Set<BookingStatus> ACTIVE_BOOKINGS = EnumSet.of(BookingStatus.CONFIRMED, BookingStatus.CHECKED_IN);
    private static final Set<TaskStatus> OPEN_TASKS = EnumSet.of(TaskStatus.PENDING, TaskStatus.IN_PROGRESS);
    private final RoomTypeRepository roomTypes; private final RoomRepository rooms; private final GuestRepository guests;
    private final ReservationRepository reservations; private final HousekeepingTaskRepository tasks;
    public HotelService(RoomTypeRepository roomTypes, RoomRepository rooms, GuestRepository guests, ReservationRepository reservations, HousekeepingTaskRepository tasks) {
        this.roomTypes = roomTypes; this.rooms = rooms; this.guests = guests; this.reservations = reservations; this.tasks = tasks;
    }

    @Transactional(readOnly = true) public List<RoomTypeResponse> roomTypes() { return roomTypes.findAll().stream().map(this::roomType).toList(); }
    @Transactional(readOnly = true) public RoomTypeResponse roomType(Long id) { return roomType(requireRoomType(id)); }
    public RoomTypeResponse createRoomType(RoomTypeRequest r) { RoomType entity = new RoomType(); apply(r, entity); return roomType(roomTypes.save(entity)); }
    public RoomTypeResponse updateRoomType(Long id, RoomTypeRequest r) { RoomType entity = requireRoomType(id); apply(r, entity); return roomType(entity); }
    public void deleteRoomType(Long id) { if (rooms.countByRoomTypeId(id) > 0) throw new BusinessRuleException("A room type with rooms cannot be deleted."); roomTypes.delete(requireRoomType(id)); }

    @Transactional(readOnly = true) public List<RoomResponse> rooms() { return rooms.findAll().stream().map(this::room).toList(); }
    @Transactional(readOnly = true) public RoomResponse room(Long id) { return room(requireRoom(id)); }
    public RoomResponse createRoom(RoomRequest r) { Room entity = new Room(); apply(r, entity); return room(rooms.save(entity)); }
    public RoomResponse updateRoom(Long id, RoomRequest r) { Room entity = requireRoom(id); apply(r, entity); return room(entity); }
    public void deleteRoom(Long id) { if (reservations.countByRoomId(id) > 0 || tasks.countByRoomId(id) > 0) throw new BusinessRuleException("A room with reservation or task history cannot be deleted; set active to false instead."); rooms.delete(requireRoom(id)); }
    @Transactional(readOnly = true) public List<RoomResponse> availableRooms(LocalDate from, LocalDate to) {
        validDates(from, to);
        return rooms.findByActiveTrueAndRoomStatusNot(RoomStatus.OUT_OF_SERVICE).stream()
                .filter(room -> room.getRoomStatus() != RoomStatus.CLEANING)
                .filter(room -> reservations.findOverlaps(room.getId(), from, to, ACTIVE_BOOKINGS, null).isEmpty())
                .map(this::room).toList();
    }

    @Transactional(readOnly = true) public List<GuestResponse> guests() { return guests.findAll().stream().map(this::guest).toList(); }
    @Transactional(readOnly = true) public GuestResponse guest(Long id) { return guest(requireGuest(id)); }
    public GuestResponse createGuest(GuestRequest r) { Guest entity = new Guest(); apply(r, entity); return guest(guests.save(entity)); }
    public GuestResponse updateGuest(Long id, GuestRequest r) { Guest entity = requireGuest(id); apply(r, entity); return guest(entity); }
    public void deleteGuest(Long id) { if (reservations.countByGuestId(id) > 0) throw new BusinessRuleException("A guest with reservation history cannot be deleted."); guests.delete(requireGuest(id)); }

    @Transactional(readOnly = true) public List<ReservationResponse> reservations() { return reservations.findAll().stream().map(this::reservation).toList(); }
    @Transactional(readOnly = true) public ReservationResponse reservation(Long id) { return reservation(requireReservation(id)); }
    public ReservationResponse createReservation(ReservationRequest r) { Reservation entity = new Reservation(); apply(r, entity, null); return reservation(reservations.save(entity)); }
    public ReservationResponse updateReservation(Long id, ReservationRequest r) { Reservation entity = requireReservation(id); if (entity.getBookingStatus() == BookingStatus.CHECKED_OUT) throw new BusinessRuleException("A checked-out reservation cannot be edited."); apply(r, entity, id); return reservation(entity); }
    public void deleteReservation(Long id) { Reservation r = requireReservation(id); if (r.getBookingStatus() == BookingStatus.CHECKED_IN) throw new BusinessRuleException("Check out the guest before deleting the reservation."); reservations.delete(r); }
    public ReservationResponse checkIn(Long id) {
        Reservation r = requireReservation(id);
        if (r.getBookingStatus() != BookingStatus.CONFIRMED) throw new BusinessRuleException("Only a confirmed reservation can be checked in.");
        if (!reservations.findOverlaps(r.getRoom().getId(), r.getCheckInDate(), r.getCheckOutDate(), ACTIVE_BOOKINGS, r.getId()).isEmpty()) throw new BusinessRuleException("This room is no longer available for the reservation dates.");
        r.setBookingStatus(BookingStatus.CHECKED_IN); r.getRoom().setRoomStatus(RoomStatus.OCCUPIED); return reservation(r);
    }
    public ReservationResponse checkOut(Long id) {
        Reservation r = requireReservation(id);
        if (r.getBookingStatus() != BookingStatus.CHECKED_IN) throw new BusinessRuleException("Only a checked-in reservation can be checked out.");
        r.setBookingStatus(BookingStatus.CHECKED_OUT); r.getRoom().setRoomStatus(RoomStatus.CLEANING);
        HousekeepingTask task = tasks.findFirstByReservationIdAndTaskType(r.getId(), TaskType.CLEANING).orElseGet(HousekeepingTask::new);
        task.setRoom(r.getRoom()); task.setReservation(r); task.setTaskDate(LocalDate.now()); task.setTaskType(TaskType.CLEANING); task.setTaskStatus(TaskStatus.PENDING);
        task.setRemarks("Checkout cleaning for " + r.getReservationNumber()); tasks.save(task); return reservation(r);
    }
    public ReservationResponse cancelReservation(Long id) { Reservation r = requireReservation(id); if (r.getBookingStatus() == BookingStatus.CHECKED_IN) throw new BusinessRuleException("A checked-in reservation must be checked out, not cancelled."); r.setBookingStatus(BookingStatus.CANCELLED); return reservation(r); }

    @Transactional(readOnly = true) public List<HousekeepingTaskResponse> tasks() { return tasks.findAll().stream().map(this::task).toList(); }
    @Transactional(readOnly = true) public HousekeepingTaskResponse task(Long id) { return task(requireTask(id)); }
    public HousekeepingTaskResponse createTask(HousekeepingTaskRequest r) { HousekeepingTask entity = new HousekeepingTask(); apply(r, entity); completeRoomIfNeeded(entity); return task(tasks.save(entity)); }
    public HousekeepingTaskResponse updateTask(Long id, HousekeepingTaskRequest r) { HousekeepingTask entity = requireTask(id); apply(r, entity); completeRoomIfNeeded(entity); return task(entity); }
    public void deleteTask(Long id) { HousekeepingTask task = requireTask(id); Room room = task.getRoom(); tasks.delete(task); tasks.flush(); markRoomReadyWhenClean(room); }

    @Transactional(readOnly = true) public DashboardResponse dashboard() {
        List<RoomResponse> cleaning = rooms.findByRoomStatus(RoomStatus.CLEANING).stream().map(this::room).toList();
        return new DashboardResponse(rooms.count(), rooms.findByRoomStatus(RoomStatus.READY).size(), rooms.findByRoomStatus(RoomStatus.OCCUPIED).size(), cleaning.size(),
                reservations.countByBookingStatusIn(ACTIVE_BOOKINGS), tasks.countByTaskStatusIn(OPEN_TASKS), cleaning);
    }

    private void apply(RoomTypeRequest r, RoomType e) { e.setTypeName(r.typeName().trim()); e.setDescription(blankToNull(r.description())); e.setBaseRate(r.baseRate()); e.setMaxOccupancy(r.maxOccupancy()); }
    private void apply(RoomRequest r, Room e) { e.setRoomNumber(r.roomNumber().trim()); e.setFloor(r.floor()); e.setRoomType(requireRoomType(r.roomTypeId())); e.setRoomStatus(r.roomStatus()); e.setActive(r.active()); }
    private void apply(GuestRequest r, Guest e) { e.setGuestCode(r.guestCode().trim()); e.setFullName(r.fullName().trim()); e.setPhone(blankToNull(r.phone())); e.setEmail(blankToNull(r.email())); e.setAddress(blankToNull(r.address())); e.setIdentityType(r.identityType().trim()); e.setIdentityReference(r.identityReference().trim()); }
    private void apply(ReservationRequest r, Reservation e, Long ownId) {
        validDates(r.checkInDate(), r.checkOutDate()); Room room = requireRoom(r.roomId());
        if (!room.isActive() || room.getRoomStatus() == RoomStatus.OUT_OF_SERVICE) throw new BusinessRuleException("The selected room is not active and bookable.");
        if (r.guestCount() > room.getRoomType().getMaxOccupancy()) throw new BusinessRuleException("Guest count exceeds the room's maximum occupancy.");
        BookingStatus status = r.bookingStatus() == null ? BookingStatus.CONFIRMED : r.bookingStatus();
        if (ACTIVE_BOOKINGS.contains(status) && !reservations.findOverlaps(room.getId(), r.checkInDate(), r.checkOutDate(), ACTIVE_BOOKINGS, ownId).isEmpty()) throw new BusinessRuleException("The room already has an overlapping active reservation.");
        long nights = ChronoUnit.DAYS.between(r.checkInDate(), r.checkOutDate());
        BigDecimal total = room.getRoomType().getBaseRate().multiply(BigDecimal.valueOf(nights)).setScale(2, RoundingMode.HALF_UP);
        e.setReservationNumber(r.reservationNumber().trim()); e.setGuest(requireGuest(r.guestId())); e.setRoom(room); e.setCheckInDate(r.checkInDate()); e.setCheckOutDate(r.checkOutDate()); e.setGuestCount(r.guestCount()); e.setBookingStatus(status); e.setTotalAmount(total);
    }
    private void apply(HousekeepingTaskRequest r, HousekeepingTask e) { e.setRoom(requireRoom(r.roomId())); e.setReservation(r.reservationId() == null ? null : requireReservation(r.reservationId())); e.setTaskDate(r.taskDate()); e.setTaskType(r.taskType()); e.setAssignedTo(blankToNull(r.assignedTo())); e.setTaskStatus(r.taskStatus()); e.setRemarks(blankToNull(r.remarks())); }
    private void completeRoomIfNeeded(HousekeepingTask task) { if (task.getTaskStatus() == TaskStatus.COMPLETED) markRoomReadyWhenClean(task.getRoom()); }
    private void markRoomReadyWhenClean(Room room) { if (!tasks.existsByRoomIdAndTaskStatusIn(room.getId(), OPEN_TASKS) && room.getRoomStatus() == RoomStatus.CLEANING) room.setRoomStatus(RoomStatus.READY); }
    private void validDates(LocalDate from, LocalDate to) { if (!to.isAfter(from)) throw new BusinessRuleException("Check-out date must be after check-in date."); }
    private String blankToNull(String s) { return s == null || s.isBlank() ? null : s.trim(); }
    private RoomType requireRoomType(Long id) { return roomTypes.findById(id).orElseThrow(() -> new NotFoundException("Room type " + id + " was not found.")); }
    private Room requireRoom(Long id) { return rooms.findById(id).orElseThrow(() -> new NotFoundException("Room " + id + " was not found.")); }
    private Guest requireGuest(Long id) { return guests.findById(id).orElseThrow(() -> new NotFoundException("Guest " + id + " was not found.")); }
    private Reservation requireReservation(Long id) { return reservations.findById(id).orElseThrow(() -> new NotFoundException("Reservation " + id + " was not found.")); }
    private HousekeepingTask requireTask(Long id) { return tasks.findById(id).orElseThrow(() -> new NotFoundException("Housekeeping task " + id + " was not found.")); }
    private RoomTypeResponse roomType(RoomType e) { return new RoomTypeResponse(e.getId(), e.getTypeName(), e.getDescription(), e.getBaseRate(), e.getMaxOccupancy()); }
    private RoomResponse room(Room e) { return new RoomResponse(e.getId(), e.getRoomNumber(), e.getFloor(), e.getRoomType().getId(), e.getRoomType().getTypeName(), e.getRoomStatus(), e.isActive()); }
    private GuestResponse guest(Guest e) { return new GuestResponse(e.getId(), e.getGuestCode(), e.getFullName(), e.getPhone(), e.getEmail(), e.getAddress(), e.getIdentityType(), e.getIdentityReference()); }
    private ReservationResponse reservation(Reservation e) {
        long nights = ChronoUnit.DAYS.between(e.getCheckInDate(), e.getCheckOutDate());
        return new ReservationResponse(e.getId(), e.getReservationNumber(), e.getGuest().getId(), e.getGuest().getFullName(), e.getRoom().getId(), e.getRoom().getRoomNumber(), e.getCheckInDate(), e.getCheckOutDate(), e.getGuestCount(), e.getBookingStatus(), e.getRoom().getRoomType().getBaseRate(), nights, e.getTotalAmount());
    }
    private HousekeepingTaskResponse task(HousekeepingTask e) { return new HousekeepingTaskResponse(e.getId(), e.getRoom().getId(), e.getRoom().getRoomNumber(), e.getReservation() == null ? null : e.getReservation().getId(), e.getReservation() == null ? null : e.getReservation().getReservationNumber(), e.getTaskDate(), e.getTaskType(), e.getAssignedTo(), e.getTaskStatus(), e.getRemarks()); }
}
