package com.example.hotel_booking.repository;

import com.example.hotel_booking.entity.Booking;
import com.example.hotel_booking.entity.Room;
import com.example.hotel_booking.entity.Status;
import com.example.hotel_booking.entity.User;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BookingRepository extends JpaRepository<Booking,Long> {

    List<Booking> findByRoomAndBookingStatus(@NotNull Room room, Status status);


    List<Booking> findByUser(User user);

    boolean existsByRoomAndBookingStatus(Room room, Status status);
}
