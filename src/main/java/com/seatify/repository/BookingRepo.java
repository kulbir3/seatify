package com.seatify.repository;

import com.seatify.entity.Booking;
import com.seatify.entity.Booking.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.*;

public interface BookingRepo extends JpaRepository<Booking, Long> {

    List<Booking> findByUser_IdOrderByBookingDateDesc(Long userId);

    List<Booking> findByStatus(BookingStatus status);

    List<Booking> findByEvent_Id(Long eventId);

    Optional<Booking> findByIdAndUser_Id(Long bookingId, Long userId);

    List<Booking> findByEvent_IdAndStatus(
            Long eventId,
            BookingStatus status
    );

    @EntityGraph(attributePaths = {"user", "event"})
    Page<Booking> findByUser_IdOrderByBookingDateDesc(
            Long userId, Pageable pageable);

    long countByStatus(BookingStatus status);

    boolean existsByEvent_Id(Long eventId);

    @EntityGraph(attributePaths = {"user", "event"})
    Page<Booking> findAllByOrderByBookingDateDesc(Pageable pageable);

    @EntityGraph(attributePaths = {"user", "event"})
    Page<Booking> findByStatusOrderByBookingDateDesc(
            BookingStatus status,
            Pageable pageable
    );
}