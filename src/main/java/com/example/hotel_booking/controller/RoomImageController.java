package com.example.hotel_booking.controller;

import com.example.hotel_booking.entity.Room;
import com.example.hotel_booking.repository.RoomRepository;
import com.example.hotel_booking.service.FileService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;

@RestController
@RequestMapping("/api/rooms")
public class RoomImageController {

    private final FileService fileService;
    private final RoomRepository roomRepository;

    public RoomImageController(FileService fileService, RoomRepository roomRepository) {
        this.fileService = fileService;
        this.roomRepository = roomRepository;
    }

    @PostMapping("/{roomNumber}/image")
    public ResponseEntity<?> uploadImage(@PathVariable Integer roomNumber,
                                         @RequestParam("file") MultipartFile file
    ) throws IOException {

        Room room = roomRepository.findByRoomNumber(roomNumber).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Room not found")
        );

        if (room.getImageName() != null) {
            fileService.deleteFile(room.getImageName());
        }

        String fileName = fileService.saveFile(file);
        room.setImageName(fileName);
        roomRepository.save(room);
        return ResponseEntity.ok("Image uploaded");
    }

    @GetMapping(value = "/{roomNumber}/image", produces = MediaType.IMAGE_JPEG_VALUE)
    public byte[] getImage(@PathVariable Integer roomNumber) throws IOException {
        Room room = roomRepository.findByRoomNumber(roomNumber).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Room not found")
        );

        if (room.getImageName() == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Image not found");
        }

        return fileService.getFile(room.getImageName());
    }

    @DeleteMapping("/{roomNumber}/image")
    public ResponseEntity<?> deleteImage(@PathVariable Integer roomNumber) throws IOException {
        Room room = roomRepository.findByRoomNumber(roomNumber).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Room not found")
        );

        if (room.getImageName() == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Image not found");
        }

        fileService.deleteFile(room.getImageName());
        room.setImageName(null);
        roomRepository.save(room);
        return ResponseEntity.ok("Image deleted");
    }
}
