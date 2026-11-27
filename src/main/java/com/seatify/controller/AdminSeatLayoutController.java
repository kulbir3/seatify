package com.seatify.controller;

import com.seatify.entity.SeatSection;
import com.seatify.service.AdminSeatLayoutService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/venues/{venueId}/seats")
public class AdminSeatLayoutController {

    private final AdminSeatLayoutService seatLayoutService;

    public AdminSeatLayoutController(
            AdminSeatLayoutService seatLayoutService) {
        this.seatLayoutService = seatLayoutService;
    }

    @GetMapping
    public String showSections(
            @PathVariable Long venueId,
            Model model) {

        model.addAttribute("venue", seatLayoutService.getVenue(venueId));
        model.addAttribute(
                "sections",
                seatLayoutService.getSectionsByVenue(venueId));

        return "admin/seat-sections";
    }

    @GetMapping("/sections/add")
    public String showAddSectionForm(
            @PathVariable Long venueId,
            Model model) {

        model.addAttribute("venue", seatLayoutService.getVenue(venueId));
        model.addAttribute("section", new SeatSection());
        model.addAttribute(
                "sectionTypes",
                SeatSection.SectionType.values());

        return "admin/add-seat-section";
    }

    @PostMapping("/sections/add")
    public String addSection(
            @PathVariable Long venueId,
            @ModelAttribute("section") SeatSection section,
            @RequestParam Integer totalSeats,
            RedirectAttributes redirectAttributes) {

        try {
            seatLayoutService.addSection(venueId, section, totalSeats);

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Section and " + totalSeats + " seats added successfully.");

            return "redirect:/admin/venues/" + venueId + "/seats";

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute("error", e.getMessage());

            return "redirect:/admin/venues/" + venueId + "/seats/sections/add";
        }
    }
}