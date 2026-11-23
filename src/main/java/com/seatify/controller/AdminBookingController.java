package com.seatify.controller;

import com.seatify.entity.Booking;
import com.seatify.entity.Booking.BookingStatus;
import com.seatify.service.AdminBookingService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/bookings")
public class AdminBookingController {

    private final AdminBookingService bookingService;

    public AdminBookingController(AdminBookingService bookingService) {
        this.bookingService = bookingService;
    }

    @GetMapping
    public String showBookings(
            @RequestParam(required = false) String status,
            Model model) {

        if (status == null || status.isBlank()) {
            model.addAttribute("bookings",
                    bookingService.getAllBookings());
        } else {
            try {
                BookingStatus bookingStatus =
                        BookingStatus.valueOf(status.toUpperCase());

                model.addAttribute("bookings",
                        bookingService.getBookingsByStatus(bookingStatus));

            } catch (IllegalArgumentException e) {
                model.addAttribute("error", "Invalid booking status.");
                model.addAttribute("bookings",
                        bookingService.getAllBookings());
            }
        }

        model.addAttribute("selectedStatus", status);

        return "admin/bookings";
    }

    @GetMapping("/{id}")
    public String viewBooking(
            @PathVariable Long id,
            Model model) {

        model.addAttribute("booking",
                bookingService.getBookingById(id));

        model.addAttribute("details",
                bookingService.getBookingDetails(id));

        return "admin/booking-details";
    }

    @PostMapping("/{id}/cancel")
    public String cancelBooking(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        try {
            bookingService.cancelBooking(id);

            redirectAttributes.addFlashAttribute(
                    "success", "Booking cancelled successfully.");

        } catch (IllegalArgumentException |
                 IllegalStateException e) {

            redirectAttributes.addFlashAttribute(
                    "error", e.getMessage());
        }

        return "redirect:/admin/bookings";
    }
}