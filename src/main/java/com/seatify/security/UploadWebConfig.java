package com.seatify.security;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Files;
import java.nio.file.Path;

@Configuration
public class UploadWebConfig implements WebMvcConfigurer {

    private final Path uploadDirectory =
            Path.of("uploads", "events").toAbsolutePath().normalize();

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        try {
            Files.createDirectories(uploadDirectory);
        } catch (Exception e) {
            throw new IllegalStateException(
                    "Could not create image upload directory."
            );
        }

        registry.addResourceHandler("/uploads/events/**")
                .addResourceLocations(uploadDirectory.toUri().toString());
    }
}
