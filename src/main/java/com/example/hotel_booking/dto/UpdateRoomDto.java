package com.example.hotel_booking.dto;

import com.example.hotel_booking.entity.RoomType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class UpdateRoomDto {
    private Integer roomNumber;
    private RoomType roomType;
    private BigDecimal price;
    private Integer capacity;
    private String description;
}
