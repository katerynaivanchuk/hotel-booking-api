package com.example.hotel_booking.service;

import com.example.hotel_booking.dto.CreateRoomDto;
import com.example.hotel_booking.dto.RoomFilterDto;
import com.example.hotel_booking.dto.UpdateRoomDto;
import com.example.hotel_booking.entity.Booking;
import com.example.hotel_booking.entity.Room;
import com.example.hotel_booking.entity.Status;
import com.example.hotel_booking.repository.BookingRepository;
import com.example.hotel_booking.repository.RoomRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import org.springframework.cache.annotation.Caching;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class RoomService {

    private final RoomRepository roomRepository;
    private final BookingService bookingService;
    private final BookingRepository bookingRepository;
    public RoomService(RoomRepository roomRepository, BookingService bookingService, BookingRepository bookingRepository) {
        this.roomRepository = roomRepository;
        this.bookingService = bookingService;
        this.bookingRepository = bookingRepository;
    }

    @Caching(evict = {
            @CacheEvict(value = "allRooms", allEntries = true),
            @CacheEvict(value = "roomByNumber", allEntries = true)
    })
    public void createRoom(CreateRoomDto createRoomDto){

        if(roomRepository.existsByRoomNumber(createRoomDto.getRoomNumber())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Room with this number already exists"
            );
        }

        Room room = new Room();
        room.setRoomNumber(createRoomDto.getRoomNumber());
        room.setRoomType(createRoomDto.getRoomType());
        room.setPrice(createRoomDto.getPrice());
        room.setCapacity(createRoomDto.getCapacity());
        room.setDescription(createRoomDto.getDescription());
        roomRepository.save(room);
    }

    @Cacheable(value = "roomByNumber", key = "#roomNumber")
    public Room getRoomByRoomNumber(Integer roomNumber) {
        System.out.println("Fetching room by number from DB...");
        return roomRepository.findByRoomNumber(roomNumber)
                .orElseThrow(
                        () -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND, "Room not found"
                        )
                );
    }

    @Cacheable("allRooms")
    public List<Room> getAllRooms() {
        System.out.println("Fetching rooms from DB...");
        return roomRepository.findAll();
    }

    @Caching(evict = {
            @CacheEvict(value = "allRooms", allEntries = true),
            @CacheEvict(value = "roomByNumber", allEntries = true)
    })
    public void deleteRoom(Integer roomNumber) {
        Room room = roomRepository.findByRoomNumber(roomNumber)
                .orElseThrow(
                        () -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND, "Room not found"
                        )
                );
        if (bookingRepository.existsByRoomAndBookingStatus(room, Status.CONFIRMED)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cannot delete room with confirmed bookings"
            );
        }
        room.setActive(false);
        roomRepository.save(room);
    }

    @Caching(evict = {
            @CacheEvict(value = "allRooms", allEntries = true),
            @CacheEvict(value = "roomByNumber", allEntries = true)
    })
    public void updateRoom(Integer roomNumber, UpdateRoomDto updateRoomDto) {
        Room room = roomRepository.findByRoomNumber(roomNumber)
                .orElseThrow(
                        () -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND, "Room not found"
                        )
                );

        if (updateRoomDto.getRoomNumber() != null &&
                !updateRoomDto.getRoomNumber().equals(room.getRoomNumber())) {

            if (roomRepository.existsByRoomNumber(updateRoomDto.getRoomNumber())) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Room with this number already exists"
                );
            }

            room.setRoomNumber(updateRoomDto.getRoomNumber());
        }
        if(updateRoomDto.getDescription() != null) {
            room.setDescription(updateRoomDto.getDescription());
        }
        if(updateRoomDto.getPrice() != null) {
            room.setPrice(updateRoomDto.getPrice());
        }
        if(updateRoomDto.getCapacity() != null) {
            room.setCapacity(updateRoomDto.getCapacity());
        }
        if(updateRoomDto.getRoomType() != null) {
            room.setRoomType(updateRoomDto.getRoomType());
        }
        roomRepository.save(room);
    }

    public List<Room> filterRooms(RoomFilterDto roomFilterDto) {
        Specification<Room> spec = (root, query, cb) -> null;

        if (roomFilterDto.getCapacity() != null) {
            spec = spec.and((root, query, cb) ->
                    cb.equal(root.get("capacity"), roomFilterDto.getCapacity()));
        }

        if (roomFilterDto.getRoomType() != null) {
            spec = spec.and((root, query, cb) ->
                    cb.equal(root.get("roomType"), roomFilterDto.getRoomType()));
        }

        if (roomFilterDto.getMinPrice() != null) {
            spec = spec.and((root, query, cb) ->
                    cb.greaterThanOrEqualTo(root.get("price"), roomFilterDto.getMinPrice()));
        }

        if (roomFilterDto.getMaxPrice() != null) {
            spec = spec.and((root, query, cb) ->
                    cb.lessThanOrEqualTo(root.get("price"), roomFilterDto.getMaxPrice()));
        }

        if (roomFilterDto.getActive() != null) {
            spec = spec.and((root, query, cb) ->
                    cb.equal(root.get("active"), roomFilterDto.getActive()));
        }

        if (roomFilterDto.getCheckIn() != null && roomFilterDto.getCheckOut() != null) {
            spec = spec.and((root, query, cb) -> {

                assert query != null;
                Subquery<Long> subquery = query.subquery(Long.class);
                Root<Booking> booking = subquery.from(Booking.class);

                subquery.select(cb.literal(1L));

                subquery.where(
                        cb.equal(booking.get("room"), root),
                        cb.lessThan(booking.get("checkOut"), roomFilterDto.getCheckIn())
                                .not(),
                        cb.greaterThan(booking.get("checkIn"), roomFilterDto.getCheckOut())
                                .not()
                );

                return cb.not(cb.exists(subquery));
            });
        }

        return roomRepository.findAll(spec);
    }

    public List<Room> getAvailableRooms(){
        LocalDate today = LocalDate.now();
        LocalDate todayPlusThreeDays = today.plusDays(3);

        List<Room> rooms = roomRepository.findAll();
        List<Room> availableRooms = new ArrayList<>();

        for(Room room : rooms) {
            if(room.isActive() && bookingService.isRoomAvailable(room, today,todayPlusThreeDays)) {
                availableRooms.add(room);
            }
        }
         return availableRooms;
    }

    public List<Room> getAvailableRoomsByDate(LocalDate checkIn, LocalDate checkOut) {
        List<Room> availableRooms = new ArrayList<>();
        List<Room> rooms = roomRepository.findAll();

        LocalDate today = LocalDate.now();

        if (checkIn.isBefore(today)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Check-in date cannot be in the past");
        }

        if (!checkOut.isAfter(checkIn)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Check-out must be after check-in");
        }

        for(Room room : rooms) {
            if(room.isActive() && bookingService.isRoomAvailable(room, checkIn,checkOut)) {
                availableRooms.add(room);
            }
        }
        return availableRooms;
    }

}
