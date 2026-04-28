package com.example.hotel_booking.config;

import com.example.hotel_booking.entity.*;
import com.example.hotel_booking.repository.BookingRepository;
import com.example.hotel_booking.repository.RoomRepository;
import com.example.hotel_booking.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Random;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final RoomRepository roomRepository;
    private final BookingRepository bookingRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(
            UserRepository userRepository,
            RoomRepository roomRepository,
            BookingRepository bookingRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.roomRepository = roomRepository;
        this.bookingRepository = bookingRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0
                || roomRepository.count() > 0
                || bookingRepository.count() > 0) {
            return;
        }

        for (int i = 1; i <= 20; i++) {
            Room room = getRoom(i);

            roomRepository.save(room);
        }

        User admin = new User();
        admin.setName("Kateryna");
        admin.setEmail("kateryna@gmail.com");
        admin.setPassword(passwordEncoder.encode("12345678"));
        admin.setRole(Role.ADMIN);
        userRepository.save(admin);


        for (int i = 1; i <= 20; i++) {
            User user = new User();
            user.setName("User" + i);
            user.setEmail("user" + i + "@gmail.com");
            user.setPassword(passwordEncoder.encode("12345678"));
            user.setRole(Role.CLIENT);

            userRepository.save(user);
        }

        List<User> users = userRepository.findAll()
                .stream()
                .filter(user -> user.getRole() == Role.CLIENT)
                .toList();
        List<Room> rooms = roomRepository.findAll();

        Random random = new Random();

        for (int i = 0; i < 30; i++) {
            Booking booking = new Booking();

            Room room = rooms.get(random.nextInt(rooms.size()));
            booking.setUser(users.get(random.nextInt(users.size())));
            booking.setRoom(room);

            LocalDate start = LocalDate.now().plusDays(random.nextInt(10));
            booking.setCheckIn(start);
            LocalDate end = start.plusDays(1 + random.nextInt(5));
            booking.setCheckOut(end);

            booking.setBookingStatus(Status.CONFIRMED);
            booking.setPricePerNight(room.getPrice());

            BigDecimal roomPricePerNight = room.getPrice();
            long days = ChronoUnit.DAYS.between(start, end);
            BigDecimal totalPrice = roomPricePerNight.multiply(BigDecimal.valueOf(days));
            booking.setTotalPrice(totalPrice);

            bookingRepository.save(booking);
        }
    }

    private static Room getRoom(int i) {
        Room room = new Room();
        room.setRoomNumber(100 + i);

        if (i % 3 == 0) {
            room.setRoomType(RoomType.SUITE);
            room.setPrice(BigDecimal.valueOf(200));
            room.setCapacity(4);
            room.setDescription("Spacious suite with premium amenities");
        } else if (i % 2 == 0) {
            room.setRoomType(RoomType.DELUXE);
            room.setPrice(BigDecimal.valueOf(120));
            room.setCapacity(3);
            room.setDescription("Comfortable deluxe room with extra space");
        } else {
            room.setRoomType(RoomType.STANDARD);
            room.setPrice(BigDecimal.valueOf(80));
            room.setCapacity(2);
            room.setDescription("Standard room for a short stay");
        }

        room.setActive(true);
        return room;
    }
}