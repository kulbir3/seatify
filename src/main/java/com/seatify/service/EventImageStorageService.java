package com.seatify.service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Set;
import java.util.UUID;

@Service
public class EventImageStorageService {

    private final Path uploadDirectory =
            Paths.get("uploads", "events").toAbsolutePath().normalize();

    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024;

    private static final Set<String> ALLOWED_TYPES = Set.of(
            "image/jpeg",
            "image/png",
            "image/webp"
    );

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(
            ".jpg",
            ".jpeg",
            ".png",
            ".webp"
    );

    public EventImageStorageService() {
        try {
            Files.createDirectories(uploadDirectory);
        } catch (IOException e) {
            throw new IllegalStateException("Could not create image upload directory.");
        }
    }

    public String saveImage(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return null;
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException(
                    "Image size must not exceed 5 MB."
            );
        }

        String contentType = file.getContentType();

        if (contentType == null || !ALLOWED_TYPES.contains(contentType.toLowerCase())) {
            throw new IllegalArgumentException(
                    "Only JPG, JPEG, PNG and WebP images are allowed."
            );
        }

        String originalName = file.getOriginalFilename();

        if (originalName == null) {
            throw new IllegalArgumentException("Invalid image file.");
        }

        String extension = originalName.substring(
                originalName.lastIndexOf('.')
        ).toLowerCase();

        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new IllegalArgumentException(
                    "Invalid image file extension."
            );
        }

        if (!extensionMatchesType(extension, contentType)) {
            throw new IllegalArgumentException(
                    "Image file extension does not match its file type."
            );
        }

        String fileName = UUID.randomUUID() + extension;

        try {
            Path destination = uploadDirectory.resolve(fileName).normalize();

            if (!destination.startsWith(uploadDirectory)) {
                throw new IllegalArgumentException("Invalid image file path.");
            }

            Files.copy(file.getInputStream(), destination);

            return "/uploads/events/" + fileName;

        } catch (IOException e) {
            throw new IllegalStateException("Could not save event image.");
        }
    }

    private boolean extensionMatchesType(String extension, String contentType) {
        return switch (contentType.toLowerCase()) {
            case "image/jpeg" ->
                    extension.equals(".jpg") || extension.equals(".jpeg");
            case "image/png" -> extension.equals(".png");
            case "image/webp" -> extension.equals(".webp");
            default -> false;
        };
    }

    public void deleteImage(String imagePath) {
        if (imagePath == null || !imagePath.startsWith("/uploads/events/")) {
            return;
        }

        try {
            String fileName = imagePath.substring("/uploads/events/".length());

            if (fileName.isBlank() || fileName.contains("/") || fileName.contains("\\")) {
                return;
            }

            Path file = uploadDirectory.resolve(fileName).normalize();

            if (file.startsWith(uploadDirectory)) {
                Files.deleteIfExists(file);
            }
        } catch (IOException ignored) {
        }
    }
}
