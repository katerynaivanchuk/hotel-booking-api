package com.example.hotel_booking.controller;

import com.example.hotel_booking.dto.BookingAdminResponseDto;
import com.example.hotel_booking.dto.CreateBookingDto;
import com.example.hotel_booking.entity.Booking;
import com.example.hotel_booking.service.BookingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingService bookingService;
    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @PostMapping("/create-booking")
    public ResponseEntity<?> createBooking(@Valid @RequestBody CreateBookingDto createBookingDto,
                                           Authentication authentication) {
        bookingService.createBooking(createBookingDto, authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @GetMapping("/all")
    public List<BookingAdminResponseDto> getAllBookings(){
        return bookingService.getAllBookings();
    }

    @GetMapping("/{id}")
    public BookingAdminResponseDto getBookingById(@PathVariable Long id){
        return bookingService.getBookingById(id);
    }

    //delete = cancel -> status.CANCELED
    @PatchMapping("/{id}/cancel")
    public ResponseEntity<?> cancelBookingById(@PathVariable Long id, Authentication authentication){
        String email = authentication.getName();
        bookingService.cancelBooking(id, email);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/user/{userId}")
    public List<BookingAdminResponseDto> getBookingByUserId(@PathVariable Long userId){
        return bookingService.getBookingsByUserId(userId);
    }
}
