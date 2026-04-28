package com.example.hotel_booking.dto;

import com.example.hotel_booking.entity.RoomType;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CreateRoomDto {

    @NotNull
    private Integer roomNumber;

    @NotNull
    private RoomType roomType;

    @NotNull
    private BigDecimal price;

    @NotNull
    @Min(1)
    @Max(7)
    private Integer capacity;

    @NotBlank
    private String description;
}
