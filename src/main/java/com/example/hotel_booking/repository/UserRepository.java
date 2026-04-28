package com.example.hotel_booking.repository;

import com.example.hotel_booking.entity.User;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User,Long> {

    boolean existsByEmail(@Email @NotBlank String email);

    Optional<User> findByEmail(String email);
}
