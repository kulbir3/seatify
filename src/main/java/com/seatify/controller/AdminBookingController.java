package com.seatify.controller;

import com.seatify.entity.Booking.BookingStatus;
import com.seatify.service.AdminBookingService;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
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
            @RequestParam(defaultValue = "0") int page,
            Model model) {

        int pageSize = 10;

        if (page < 0) {
            page = 0;
        }

        BookingStatus bookingStatus = null;

        if (status != null && !status.isBlank()) {
            try {
                bookingStatus = BookingStatus.valueOf(status.toUpperCase());
            } catch (IllegalArgumentException e) {
                model.addAttribute("error", "Invalid booking status.");
                status = null;
            }
        }

        Pageable pageable = PageRequest.of(
                page,
                pageSize,
                Sort.by("bookingDate").descending()
        );

        Page<com.seatify.entity.Booking> bookingPage;

        if (bookingStatus == null) {
            bookingPage = bookingService.getAllBookings(pageable);
        } else {
            bookingPage = bookingService.getBookingsByStatus(
                    bookingStatus, pageable);
        }

        if (bookingPage.getTotalPages() > 0 &&
                page >= bookingPage.getTotalPages()) {

            return "redirect:/admin/bookings?page="
                    + (bookingPage.getTotalPages() - 1)
                    + (status == null || status.isBlank()
                    ? ""
                    : "&status=" + status);
        }

        model.addAttribute("bookings", bookingPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", bookingPage.getTotalPages());
        model.addAttribute("totalItems", bookingPage.getTotalElements());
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
