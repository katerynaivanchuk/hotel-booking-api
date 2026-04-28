package com.example.hotel_booking.dto;

import com.example.hotel_booking.entity.Room;
import com.example.hotel_booking.entity.Status;
import com.example.hotel_booking.entity.User;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CreateBookingDto {

    @NotNull
    private Room room;

    @NotNull
    private User user;

    @NotNull
    private LocalDate checkIn;
    @NotNull
    private LocalDate checkOut;
}
