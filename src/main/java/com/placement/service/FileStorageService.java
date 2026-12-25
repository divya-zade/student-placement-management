package com.placement.service;

import java.io.IOException;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import javax.imageio.ImageIO;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
@Service
public class FileStorageService {

    private final Path uploadDirectory =
            Paths.get("uploads").toAbsolutePath().normalize();

    public FileStorageService() throws IOException {
        Files.createDirectories(uploadDirectory);
    }

    public String storeFile(MultipartFile file, String folder)
            throws IOException {

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException(
                    "Please select a file.");
        }

        if (file.getSize() > 5 * 1024 * 1024) {
            throw new IllegalArgumentException(
                    "File size must not exceed 5 MB.");
        }

        String originalName = file.getOriginalFilename();

        if (originalName == null || !originalName.contains(".")) {
            throw new IllegalArgumentException(
                    "Invalid file name.");
        }

        String extension = originalName.substring(
                originalName.lastIndexOf(".")).toLowerCase();

        if ("profile-photos".equals(folder)) {

            if (!extension.matches("\\.(jpg|jpeg|png)")) {
                throw new IllegalArgumentException(
                        "Only JPG, JPEG and PNG images are allowed.");
            }

        } else if ("resumes".equals(folder)) {

            if (!extension.equals(".pdf")) {
                throw new IllegalArgumentException(
                        "Only PDF resumes are allowed.");
            }

        } else {
            throw new IllegalArgumentException("Invalid folder.");
        }
        if ("profile-photos".equals(folder)) {

            try (var input = file.getInputStream()) {

                if (ImageIO.read(input) == null) {
                    throw new IllegalArgumentException(
                            "Invalid image file.");
                }
            }

        } else if ("resumes".equals(folder)) {

            try (var input = file.getInputStream()) {

                String header = new String(
                        input.readNBytes(5),
                        java.nio.charset.StandardCharsets.US_ASCII
                );

                if (!header.equals("%PDF-")) {
                    throw new IllegalArgumentException(
                            "Invalid PDF file.");
                }
            }
        }
        Path folderPath = uploadDirectory.resolve(folder);

        Files.createDirectories(folderPath);

        String newFileName = UUID.randomUUID() + extension;

        Path targetPath = folderPath.resolve(newFileName);

        try (var inputStream = file.getInputStream()) {
            Files.copy(inputStream, targetPath);
        }

        return folder + "/" + newFileName;
    }
    public Resource loadFile(String filePath) throws IOException {

        Path targetPath = uploadDirectory.resolve(filePath).normalize();

        if (!targetPath.startsWith(uploadDirectory)) {
            throw new IOException("Invalid file path.");
        }

        Resource resource = new UrlResource(targetPath.toUri());

        if (!resource.exists() || !resource.isReadable()) {
            throw new IOException("File not found.");
        }

        return resource;
    }
}