package com.seatify.controller;

import com.seatify.entity.Events;
import com.seatify.repository.CategoryRepo;
import com.seatify.service.EventService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

@Controller
public class HomeController {

    private final EventService eventService;
    private final CategoryRepo categoryRepo;

    public HomeController(EventService eventService, CategoryRepo categoryRepo) {
        this.eventService = eventService;
        this.categoryRepo = categoryRepo;
    }

    @GetMapping("/")
    public String home(
            @RequestParam(required = false) String searchName,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate selectedDate,
            Model model) {

        List<Events> events = eventService.getUpcomingEvents();

        if (searchName != null && !searchName.isBlank()) {
            String search = searchName.trim();

            events = events.stream()
                    .filter(event -> event.getName() != null &&
                            event.getName().toLowerCase()
                                    .contains(search.toLowerCase()))
                    .toList();
        }

        if (categoryId != null) {
            events = events.stream()
                    .filter(event -> event.getCategory() != null &&
                            Objects.equals(event.getCategory().getId(), categoryId))
                    .toList();
        }

        if (selectedDate != null) {
            events = events.stream()
                    .filter(event -> event.getEventDate() != null &&
                            event.getEventDate().equals(selectedDate))
                    .toList();
        }

        model.addAttribute("events", events);
        model.addAttribute("categories", categoryRepo.findAll());
        model.addAttribute("searchName", searchName);
        model.addAttribute("categoryId", categoryId);
        model.addAttribute("selectedDate", selectedDate);

        return "home";
    }
}
