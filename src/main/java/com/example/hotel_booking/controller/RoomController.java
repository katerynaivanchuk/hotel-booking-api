package com.example.hotel_booking.controller;

import com.example.hotel_booking.dto.CreateRoomDto;
import com.example.hotel_booking.dto.RoomFilterDto;
import com.example.hotel_booking.dto.UpdateRoomDto;
import com.example.hotel_booking.entity.Room;
import com.example.hotel_booking.service.RoomService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/rooms")
public class RoomController {

    private final RoomService roomService;

    public RoomController(RoomService roomService) {
        this.roomService = roomService;
    }

    //create
    @PostMapping("/create-room")
    public ResponseEntity<?> createRoom(@RequestBody CreateRoomDto createRoomDto) {
        roomService.createRoom(createRoomDto);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @GetMapping("/all")
    public List<Room> getAllRooms() {
        return roomService.getAllRooms();
    }

    //read
    @GetMapping("/number/{roomNumber}")
    public Room getRoomByRoomNumber(@PathVariable Integer roomNumber) {
        return roomService.getRoomByRoomNumber(roomNumber);
    }

    //update
    @PutMapping("/{roomNumber}")
    public ResponseEntity<?> updateRoom(@PathVariable Integer roomNumber, @RequestBody UpdateRoomDto updateRoomDto) {
        roomService.updateRoom(roomNumber, updateRoomDto);
        return ResponseEntity.ok().build();
    }

    //delete
    @DeleteMapping("/{roomNumber}")
    public ResponseEntity<?> deleteRoom(@PathVariable Integer roomNumber) {
        roomService.deleteRoom(roomNumber);
        return ResponseEntity.ok().build();
    }

    //today + 3 days
    @GetMapping("/available-default")
    public List<Room> getAvailableRooms() {
        return roomService.getAvailableRooms();
    }

    @GetMapping("/available")
    public List<Room> getAvailableRooms(@RequestParam LocalDate checkIn, @RequestParam LocalDate checkOut) {
        return roomService.getAvailableRoomsByDate(checkIn, checkOut);
    }

    @GetMapping("/filter")
    public List<Room> filterRooms(@ModelAttribute RoomFilterDto roomFilterDto) {
        return roomService.filterRooms(roomFilterDto);
    }
}
