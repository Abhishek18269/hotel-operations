package com.hotel.operations.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "rooms", uniqueConstraints = @UniqueConstraint(name = "uk_room_number", columnNames = "room_number"))
public class Room {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(name = "room_number", nullable = false, length = 20) private String roomNumber;
    @Column(nullable = false) private Integer floor;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "room_type_id", nullable = false) private RoomType roomType;
    @Enumerated(EnumType.STRING) @Column(name = "room_status", nullable = false, length = 30) private RoomStatus roomStatus = RoomStatus.READY;
    @Column(nullable = false) private boolean active = true;
    public Long getId() { return id; } public void setId(Long id) { this.id = id; }
    public String getRoomNumber() { return roomNumber; } public void setRoomNumber(String roomNumber) { this.roomNumber = roomNumber; }
    public Integer getFloor() { return floor; } public void setFloor(Integer floor) { this.floor = floor; }
    public RoomType getRoomType() { return roomType; } public void setRoomType(RoomType roomType) { this.roomType = roomType; }
    public RoomStatus getRoomStatus() { return roomStatus; } public void setRoomStatus(RoomStatus roomStatus) { this.roomStatus = roomStatus; }
    public boolean isActive() { return active; } public void setActive(boolean active) { this.active = active; }
}
