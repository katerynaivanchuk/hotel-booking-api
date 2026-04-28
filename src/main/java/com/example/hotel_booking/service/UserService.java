package com.example.hotel_booking.service;

import com.example.hotel_booking.dto.*;
import com.example.hotel_booking.entity.Booking;
import com.example.hotel_booking.entity.Role;
import com.example.hotel_booking.entity.Status;
import com.example.hotel_booking.entity.User;
import com.example.hotel_booking.repository.BookingRepository;
import com.example.hotel_booking.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final BookingRepository bookingRepository;
    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder, BookingRepository bookingRepository) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.bookingRepository = bookingRepository;
    }

    private UserResponseDto userToUserResponseDto(User user) {
        return new UserResponseDto(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole());
    }

    public void registerUser(RegisterUserDto registerUserDto){
        if (userRepository.existsByEmail(registerUserDto.getEmail()))
        {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "User with this email exists already"
            );
        }

        User user = new User();
        user.setName(registerUserDto.getName());
        user.setEmail(registerUserDto.getEmail());

        user.setPassword(passwordEncoder.encode(registerUserDto.getPassword()));
        user.setRole(Role.CLIENT);

        userRepository.save(user);
    }


    public UserResponseDto getUserById(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"
                ));
        return userToUserResponseDto(user);
    }

    public List<UserResponseDto> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(this::userToUserResponseDto)
                .toList();
    }

    public void deleteUserById(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"
                ));

        List<Booking> bookings = bookingRepository.findByUser(user);
        LocalDate today = LocalDate.now();

        for (Booking booking : bookings) {
            if (booking.getBookingStatus() == Status.CONFIRMED &&
                    booking.getCheckOut().isAfter(today)) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "User has active bookings"
                );
            }
        }

        userRepository.delete(user);
    }

    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"
                ));
    }

    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    public UserProfileDto getMyProfile(String email) {
        User user = getUserByEmail(email);
        UserProfileDto userProfileDto = new UserProfileDto();
        userProfileDto.setName(user.getName());
        userProfileDto.setEmail(user.getEmail());
        userProfileDto.setRole(user.getRole());
        return userProfileDto;
    }

    public void updateMyProfile(String email, UpdateProfileDto updateProfileDto) {
        User user = getUserByEmail(email);

        if(updateProfileDto.getEmail() != null && !updateProfileDto.getEmail().isEmpty()){
            if (!updateProfileDto.getEmail().equals(user.getEmail())
                    && userRepository.existsByEmail(updateProfileDto.getEmail())) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "User with this email already exists"
                );
            }
            user.setEmail(updateProfileDto.getEmail());
        }

        if(updateProfileDto.getName() != null && !updateProfileDto.getName().isEmpty()){

            user.setName(updateProfileDto.getName());
        }

        userRepository.save(user);
    }

    public void changePassword(String email, ChangePasswordDto changePasswordDto) {
        User user = getUserByEmail(email);

        String oldPassword = changePasswordDto.getOldPassword();
        String newPassword = changePasswordDto.getNewPassword();

        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Old password is incorrect");
        }
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }
}
