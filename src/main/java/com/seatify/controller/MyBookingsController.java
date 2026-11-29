package com.seatify.controller;

import com.seatify.entity.Booking;
import com.seatify.entity.BookingDetail;
import com.seatify.service.BookingService;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.*;

@Controller
public class MyBookingsController {

    private final BookingService bookingService;

    public MyBookingsController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @GetMapping("/my-bookings")
    public String showMyBookings(
            Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            Model model) {

        int pageSize = 10;

        if (page < 0) {
            page = 0;
        }

        Pageable pageable = PageRequest.of(page, pageSize);

        Page<Booking> bookingPage =
                bookingService.getUserBookings(
                        authentication.getName(),
                        pageable
                );

        if (page >= bookingPage.getTotalPages()
                && bookingPage.getTotalPages() > 0) {
            return "redirect:/my-bookings?page="
                    + (bookingPage.getTotalPages() - 1);
        }

        List<Booking> bookings = bookingPage.getContent();

        model.addAttribute("bookings", bookings);
        model.addAttribute("currentPage", bookingPage.getNumber());
        model.addAttribute("totalPages", bookingPage.getTotalPages());
        model.addAttribute("totalItems", bookingPage.getTotalElements());

        Map<Long, List<BookingDetail>> bookingDetailsMap = new HashMap<>();
        Map<Long, Boolean> cancellationAllowedMap = new HashMap<>();

        for (Booking booking : bookings) {

            bookingDetailsMap.put(
                    booking.getId(),
                    bookingService.getBookingDetails(booking.getId())
            );

            cancellationAllowedMap.put(
                    booking.getId(),
                    bookingService.canCancelBooking(booking)
            );
        }

        model.addAttribute("bookingDetailsMap", bookingDetailsMap);
        model.addAttribute("cancellationAllowedMap", cancellationAllowedMap);

        return "my-bookings";
    }
}
