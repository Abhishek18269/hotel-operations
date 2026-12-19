package com.hotel.operations.repository;
import com.hotel.operations.entity.RoomType;
import org.springframework.data.jpa.repository.JpaRepository;
public interface RoomTypeRepository extends JpaRepository<RoomType, Long> { boolean existsByTypeNameIgnoreCase(String typeName); }
