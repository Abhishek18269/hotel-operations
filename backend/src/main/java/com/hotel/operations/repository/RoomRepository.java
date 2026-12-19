package com.hotel.operations.repository;
import com.hotel.operations.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface RoomRepository extends JpaRepository<Room, Long> {
    boolean existsByRoomNumberIgnoreCase(String roomNumber);
    long countByRoomTypeId(Long roomTypeId);
    List<Room> findByActiveTrueAndRoomStatusNot(RoomStatus roomStatus);
    List<Room> findByRoomStatus(RoomStatus roomStatus);
}
