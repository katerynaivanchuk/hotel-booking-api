package com.example.hotel_booking.repository;

import com.example.hotel_booking.entity.Room;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface RoomRepository extends JpaRepository<Room,Long>, JpaSpecificationExecutor<Room> {
    boolean existsByRoomNumber(Integer roomNumber);

    Optional<Room> findByRoomNumber(Integer roomNumber);
}
