package com.seatify.controller;

import com.seatify.entity.Seat;
import com.seatify.service.AdminSeatManagementService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/venues/{venueId}/seats")
public class AdminSeatManagementController {

    private final AdminSeatManagementService seatService;

    public AdminSeatManagementController(
            AdminSeatManagementService seatService) {
        this.seatService = seatService;
    }

    @GetMapping("/{sectionId}")
    public String manageSeats(
            @PathVariable Long venueId,
            @PathVariable Long sectionId,
            Model model) {

        var section = seatService.getSection(sectionId);

        if (!section.getVenue().getId().equals(venueId)) {
            return "redirect:/admin/venues";
        }

        model.addAttribute("venueId", venueId);
        model.addAttribute("section", section);
        model.addAttribute("seats", seatService.getSeats(sectionId));

        return "admin/manage-seats";
    }

    @PostMapping("/{sectionId}/add")
    public String addSeat(
            @PathVariable Long venueId,
            @PathVariable Long sectionId,
            @ModelAttribute Seat seat,
            RedirectAttributes redirectAttributes) {

        try {
            seatService.addSeat(sectionId, seat);
            redirectAttributes.addFlashAttribute(
                    "success", "Seat added successfully.");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/admin/venues/" + venueId + "/seats/" + sectionId;
    }

    @PostMapping("/{sectionId}/delete/{seatId}")
    public String deleteSeat(
            @PathVariable Long venueId,
            @PathVariable Long sectionId,
            @PathVariable Long seatId,
            RedirectAttributes redirectAttributes) {

        try {
            seatService.deleteSeat(sectionId, seatId);
            redirectAttributes.addFlashAttribute(
                    "success", "Seat deleted successfully.");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/admin/venues/" + venueId + "/seats/" + sectionId;
    }
}