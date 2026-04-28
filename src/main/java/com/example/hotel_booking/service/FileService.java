package com.example.hotel_booking.service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.Path;

import java.io.IOException;

@Service
public class FileService {

    private final String uploadDir = "uploads/";

    public String saveFile(MultipartFile file) throws IOException {

        String originalName = file.getOriginalFilename();

        String extension = "";
        if (originalName != null && originalName.contains(".")) {
            extension = originalName.substring(originalName.lastIndexOf("."));
        }

        String fileName = java.util.UUID.randomUUID() + extension;
        Path path = Paths.get(uploadDir + fileName);

        Files.createDirectories(path.getParent());
        Files.write(path, file.getBytes());
        return fileName;
    }

    public byte[] getFile(String fileName) throws IOException {
        Path path = Paths.get(uploadDir + fileName);
        return Files.readAllBytes(path);
    }

    public void deleteFile(String fileName) throws IOException {
        Path path = Paths.get(uploadDir + fileName);
        Files.deleteIfExists(path);
    }
}
