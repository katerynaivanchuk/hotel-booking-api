package com.example.hotel_booking.service;

import com.example.hotel_booking.dto.BookingAdminResponseDto;
import com.example.hotel_booking.dto.BookingResponseDto;
import com.example.hotel_booking.dto.CreateBookingDto;
import com.example.hotel_booking.entity.*;
import com.example.hotel_booking.repository.BookingRepository;
import com.example.hotel_booking.repository.RoomRepository;
import com.example.hotel_booking.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final RoomRepository roomRepository;
    private final UserRepository userRepository;

    public BookingService(BookingRepository bookingRepository, RoomRepository roomRepository, UserRepository userRepository) {
        this.bookingRepository = bookingRepository;
        this.roomRepository = roomRepository;
        this.userRepository = userRepository;
    }

    public void createBooking(CreateBookingDto createBookingDto, String email) {
        Room room = roomRepository.findByRoomNumber(createBookingDto.getRoom().getRoomNumber())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Room not found"
                ));

        User currentUser = userRepository.findByEmail(email).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found")
        );

        User bookingUser;

        if (currentUser.getRole() == Role.ADMIN) {
            if (createBookingDto.getUser() == null || createBookingDto.getUser().getId() == null) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Admin must choose user for booking"
                );
            }

            bookingUser = userRepository.findById(createBookingDto.getUser().getId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND, "User not found"
                    ));

            if (bookingUser.getRole() == Role.ADMIN) {
                throw new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "Admin cannot create booking for another admin"
                );
            }
        } else {
            bookingUser = currentUser;
        }

        LocalDate today = LocalDate.now();

        if (createBookingDto.getCheckIn().isBefore(today)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Check-in date cannot be in the past");
        }

        if (!createBookingDto.getCheckOut().isAfter(createBookingDto.getCheckIn())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Check-out must be after check-in");
        }

        if(!room.isActive()){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Room cannot be used");
        }

        if(!isRoomAvailable(room, createBookingDto.getCheckIn(), createBookingDto.getCheckOut())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Room is not available");
        }

        BigDecimal roomPricePerNight = room.getPrice();
        long days = ChronoUnit.DAYS.between(createBookingDto.getCheckIn(), createBookingDto.getCheckOut());
        BigDecimal totalPrice = roomPricePerNight.multiply(BigDecimal.valueOf(days));

        Booking booking = new Booking();
        booking.setRoom(room);
        booking.setUser(bookingUser);
        booking.setCheckIn(createBookingDto.getCheckIn());
        booking.setCheckOut(createBookingDto.getCheckOut());
        booking.setBookingStatus(Status.CONFIRMED);
        booking.setTotalPrice(totalPrice);
        booking.setPricePerNight(roomPricePerNight);
        bookingRepository.save(booking);
    }

    public boolean isRoomAvailable(Room room, LocalDate checkIn, LocalDate checkOut) {
        List<Booking> bookings = bookingRepository.findByRoomAndBookingStatus(room, Status.CONFIRMED);

        for (Booking booking : bookings) {
            boolean overlaps = booking.getCheckIn().isBefore(checkOut)
                    && booking.getCheckOut().isAfter(checkIn);

            if (overlaps) {
                return false;
            }
        }

        return true;
    }

    public BookingAdminResponseDto mapToBookingAdminResponseDto(Booking booking) {
        BookingAdminResponseDto bookingAdminResponseDto = new BookingAdminResponseDto();

        bookingAdminResponseDto.setId(booking.getId());
        bookingAdminResponseDto.setRoomNumber(booking.getRoom().getRoomNumber());
        bookingAdminResponseDto.setRoomType(booking.getRoom().getRoomType());
        bookingAdminResponseDto.setCheckInDate(booking.getCheckIn());
        bookingAdminResponseDto.setCheckOutDate(booking.getCheckOut());
        bookingAdminResponseDto.setStatus(booking.getBookingStatus());
        bookingAdminResponseDto.setTotalPrice(booking.getTotalPrice());
        bookingAdminResponseDto.setUserId(booking.getUser().getId());
        bookingAdminResponseDto.setUserEmail(booking.getUser().getEmail());

        return bookingAdminResponseDto;
    }

    public BookingAdminResponseDto getBookingById(Long id) {
        Booking booking = bookingRepository.findById(id).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Booking not found")
        );
        return mapToBookingAdminResponseDto(booking);
    }

    public List<BookingAdminResponseDto> getAllBookings() {
        return bookingRepository.findAll()
                .stream()
                .map(b -> mapToBookingAdminResponseDto(b))
                .toList();
    }


    public List<BookingAdminResponseDto> getBookingsByUserId(Long userId) {
        User user = userRepository.findById(userId).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found")
        );
        return bookingRepository.findByUser(user)
                .stream()
                .map(booking -> mapToBookingAdminResponseDto(booking))
                .toList();

    }

    public void cancelBooking(Long id, String email) {
        Booking booking = bookingRepository.findById(id).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Booking not found")
        );

        User user = userRepository.findByEmail(email).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found")
        );

        LocalDate today = LocalDate.now();
        long daysBetween = ChronoUnit.DAYS.between(today, booking.getCheckIn());

        if (daysBetween <= 3) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cannot cancel booking less than or equal to 3 days before check-in"
            );
        }

        if(user.getRole() != Role.ADMIN){
            if(!booking.getUser().getId().equals(user.getId())){
                throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                        "This is not your booking");
            }
        }

        if (booking.getBookingStatus() == Status.CANCELED) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Booking is already canceled");
        }

        booking.setBookingStatus(Status.CANCELED);
        bookingRepository.save(booking);
    }


    public List<BookingResponseDto> getMyBookings(String email) {
        User user = userRepository.findByEmail(email).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found")
        );

        List<Booking> bookings = bookingRepository.findByUser(user);
        List<BookingResponseDto> myBookings = new ArrayList<>();

        for (Booking booking : bookings) {
            BookingResponseDto bookingResponseDto = mapToBookingResponseDto(booking);
            myBookings.add(bookingResponseDto);
        }
        return myBookings;
    }

    private static BookingResponseDto mapToBookingResponseDto(Booking booking) {
        BookingResponseDto bookingResponseDto = new BookingResponseDto();
        bookingResponseDto.setId(booking.getId());
        bookingResponseDto.setRoomNumber(booking.getRoom().getRoomNumber());
        bookingResponseDto.setRoomType(booking.getRoom().getRoomType());
        bookingResponseDto.setCheckInDate(booking.getCheckIn());
        bookingResponseDto.setCheckOutDate(booking.getCheckOut());
        bookingResponseDto.setTotalPrice(booking.getTotalPrice());
        bookingResponseDto.setStatus(booking.getBookingStatus());
        return bookingResponseDto;
    }
}
