package com.seatify.controller;

import com.seatify.entity.Events;
import com.seatify.repository.CategoryRepo;
import com.seatify.repository.VenueRepo;
import com.seatify.service.AdminEventService;
import com.seatify.service.EventImageStorageService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

@Controller
@RequestMapping("/admin/events")
public class AdminEventController {

    private final AdminEventService eventService;
    private final CategoryRepo categoryRepo;
    private final VenueRepo venueRepo;
    private final EventImageStorageService imageStorageService;

    public AdminEventController(
            AdminEventService eventService,
            CategoryRepo categoryRepo,
            VenueRepo venueRepo,
            EventImageStorageService imageStorageService) {

        this.eventService = eventService;
        this.categoryRepo = categoryRepo;
        this.venueRepo = venueRepo;
        this.imageStorageService = imageStorageService;
    }

    @GetMapping
    public String showEvents(Model model) {
        model.addAttribute("events", eventService.getAllEvents());
        return "admin/events";
    }

    @GetMapping("/add")
    public String showAddForm(Model model) {
        loadFormData(model);
        return "admin/add-event";
    }

    @PostMapping("/add")
    public String addEvent(
            @RequestParam String name,
            @RequestParam(required = false) String description,
            @RequestParam Long categoryId,
            @RequestParam Long venueId,
            @RequestParam LocalDate eventDate,
            @RequestParam LocalTime startTime,
            @RequestParam(required = false) LocalTime endTime,
            @RequestParam BigDecimal price,
            @RequestParam(required = false) MultipartFile imageFile,
            RedirectAttributes redirectAttributes) {

        String imagePath = null;

        try {
            imagePath = imageStorageService.saveImage(imageFile);

            eventService.addEvent(
                    name,
                    description,
                    categoryId,
                    venueId,
                    eventDate,
                    startTime,
                    endTime,
                    price,
                    imagePath
            );

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Event added successfully!"
            );

        } catch (RuntimeException e) {
            imageStorageService.deleteImage(imagePath);

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    e.getMessage()
            );

            return "redirect:/admin/events/add";
        }

        return "redirect:/admin/events";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        model.addAttribute("event", eventService.getEventById(id));
        loadFormData(model);
        return "admin/edit-event";
    }

    @PostMapping("/edit/{id}")
    public String updateEvent(
            @PathVariable Long id,
            @RequestParam String name,
            @RequestParam(required = false) String description,
            @RequestParam Long categoryId,
            @RequestParam Long venueId,
            @RequestParam LocalDate eventDate,
            @RequestParam LocalTime startTime,
            @RequestParam(required = false) LocalTime endTime,
            @RequestParam BigDecimal price,
            @RequestParam(required = false) MultipartFile imageFile,
            @RequestParam Events.EventStatus status,
            RedirectAttributes redirectAttributes) {

        String newImagePath = null;

        try {
            Events existingEvent = eventService.getEventById(id);
            String oldImagePath = existingEvent.getImageUrl();

            if (imageFile != null && !imageFile.isEmpty()) {
                newImagePath = imageStorageService.saveImage(imageFile);
            } else {
                newImagePath = oldImagePath;
            }

            eventService.updateEvent(
                    id,
                    name,
                    description,
                    categoryId,
                    venueId,
                    eventDate,
                    startTime,
                    endTime,
                    price,
                    newImagePath,
                    status
            );

            if (!newImagePath.equals(oldImagePath)) {
                imageStorageService.deleteImage(oldImagePath);
            }

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Event updated successfully!"
            );

        } catch (RuntimeException e) {
            if (newImagePath != null
                    && !newImagePath.equals(
                    eventService.getEventById(id).getImageUrl())) {
                imageStorageService.deleteImage(newImagePath);
            }

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    e.getMessage()
            );

            return "redirect:/admin/events/edit/" + id;
        }

        return "redirect:/admin/events";
    }

    @PostMapping("/delete/{id}")
    public String deleteEvent(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        try {
            Events event = eventService.getEventById(id);
            String imagePath = event.getImageUrl();

            eventService.deleteEvent(id);
            imageStorageService.deleteImage(imagePath);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Event deleted successfully!"
            );

        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    e.getMessage()
            );
        }

        return "redirect:/admin/events";
    }

    private void loadFormData(Model model) {
        model.addAttribute("categories", categoryRepo.findAll());
        model.addAttribute("venues", venueRepo.findAll());
        model.addAttribute("statuses", Events.EventStatus.values());
    }
}
