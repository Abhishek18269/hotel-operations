package com.hotel.operations.repository;
import com.hotel.operations.entity.Guest;
import org.springframework.data.jpa.repository.JpaRepository;
public interface GuestRepository extends JpaRepository<Guest, Long> { boolean existsByGuestCodeIgnoreCase(String guestCode); }
