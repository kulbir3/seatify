package com.seatify.service;

import com.seatify.entity.Booking;
import com.seatify.entity.Booking.BookingStatus;
import com.seatify.entity.BookingDetail;
import com.seatify.repository.BookingRepo;
import com.seatify.repository.BookingDetailRepo;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class AdminBookingService {

    private final BookingRepo bookingRepo;
    private final BookingDetailRepo bookingDetailRepo;

    public AdminBookingService(
            BookingRepo bookingRepo,
            BookingDetailRepo bookingDetailRepo) {
        this.bookingRepo = bookingRepo;
        this.bookingDetailRepo = bookingDetailRepo;
    }

    public Page<Booking> getAllBookings(Pageable pageable) {
        return bookingRepo.findAllByOrderByBookingDateDesc(pageable);
    }

    public Page<Booking> getBookingsByStatus(
            BookingStatus status,
            Pageable pageable) {
        return bookingRepo.findByStatusOrderByBookingDateDesc(status, pageable);
    }

    public Booking getBookingById(Long id) {
        return bookingRepo.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Booking not found."));
    }

    public List<BookingDetail> getBookingDetails(Long bookingId) {
        getBookingById(bookingId);
        return bookingDetailRepo.findByBooking_Id(bookingId);
    }

    @Transactional
    public void cancelBooking(Long bookingId) {

        Booking booking = bookingRepo.findById(bookingId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Booking not found."));

        if (booking.getStatus() != BookingStatus.CONFIRMED) {
            throw new IllegalStateException(
                    "Only confirmed bookings can be cancelled.");
        }

        booking.setStatus(BookingStatus.CANCELLED);

        bookingRepo.save(booking);
    }
}
