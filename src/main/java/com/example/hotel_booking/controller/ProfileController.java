package com.example.hotel_booking.controller;

import com.example.hotel_booking.dto.BookingResponseDto;
import com.example.hotel_booking.dto.ChangePasswordDto;
import com.example.hotel_booking.dto.UpdateProfileDto;
import com.example.hotel_booking.dto.UserProfileDto;
import com.example.hotel_booking.service.BookingService;
import com.example.hotel_booking.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/profile")
public class ProfileController {

    private final UserService userService;
    private final BookingService bookingService;
    public ProfileController(UserService userService, BookingService bookingService) {
        this.userService = userService;
        this.bookingService = bookingService;
    }

    @GetMapping()
    public UserProfileDto getMyProfile(Authentication authentication) {
        return userService.getMyProfile(authentication.getName());
    }


    @GetMapping("/bookings")
    public List<BookingResponseDto> getMyBookings(Authentication authentication) {
        return bookingService.getMyBookings(authentication.getName());
    }

    @PutMapping
    public ResponseEntity<?> changeProfile(Authentication authentication,
                                                @RequestBody UpdateProfileDto updateProfileDto) {
        userService.updateMyProfile(authentication.getName(), updateProfileDto);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/password")
    public ResponseEntity<?> changePassword(Authentication authentication,
                                                 @RequestBody ChangePasswordDto changePasswordDto) {
        userService.changePassword(authentication.getName(), changePasswordDto);
        return ResponseEntity.ok().build();
    }
}
