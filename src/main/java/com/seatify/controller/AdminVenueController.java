package com.seatify.controller;

import com.seatify.entity.Venue;
import com.seatify.service.AdminVenueService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/venues")
public class AdminVenueController {

    private final AdminVenueService venueService;

    public AdminVenueController(AdminVenueService venueService) {
        this.venueService = venueService;
    }

    @GetMapping
    public String showVenues(Model model) {
        model.addAttribute("venues", venueService.getAllVenues());
        return "admin/venues";
    }

    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("venue", new Venue());
        return "admin/add-venue";
    }

    @PostMapping("/add")
    public String addVenue(
            @ModelAttribute("venue") Venue venue,
            RedirectAttributes redirectAttributes) {

        try {
            venueService.addVenue(venue);
            redirectAttributes.addFlashAttribute(
                    "success", "Venue added successfully.");
            return "redirect:/admin/venues";

        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/admin/venues/add";
        }
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        model.addAttribute("venue", venueService.getVenueById(id));
        return "admin/edit-venue";
    }

    @PostMapping("/edit/{id}")
    public String updateVenue(
            @PathVariable Long id,
            @ModelAttribute("venue") Venue venue,
            RedirectAttributes redirectAttributes) {

        try {
            venueService.updateVenue(id, venue);
            redirectAttributes.addFlashAttribute(
                    "success", "Venue updated successfully.");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/admin/venues/edit/" + id;
        }

        return "redirect:/admin/venues";
    }

    @PostMapping("/delete/{id}")
    public String deleteVenue(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        try {
            venueService.deleteVenue(id);
            redirectAttributes.addFlashAttribute(
                    "success", "Venue deleted successfully.");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/admin/venues";
    }
}