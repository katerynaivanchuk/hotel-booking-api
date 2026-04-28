package com.example.hotel_booking.dto;

import com.example.hotel_booking.entity.RoomType;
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
public class RoomFilterDto {
    private Integer capacity;
    private RoomType roomType;
    private BigDecimal minPrice;
    private BigDecimal maxPrice;
    private Boolean active;
    private LocalDate checkIn;
    private LocalDate checkOut;
}
