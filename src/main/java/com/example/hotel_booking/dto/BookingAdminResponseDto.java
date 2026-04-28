package com.example.hotel_booking.dto;

import com.example.hotel_booking.entity.RoomType;
import com.example.hotel_booking.entity.Status;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class BookingAdminResponseDto {
    private Long id;
    private Integer roomNumber;
    private RoomType roomType;
    private LocalDate checkInDate;
    private LocalDate checkOutDate;
    private Status status;
    private BigDecimal totalPrice;

    private Long userId;
    private String userEmail;
}
