package com.seatify.repository;

import com.seatify.entity.Booking;
import com.seatify.entity.Booking.BookingStatus;
import com.seatify.entity.BookingDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;

import java.util.*;

public interface BookingDetailRepo
        extends JpaRepository<BookingDetail, Long> {

    List<BookingDetail> findByEvent_Id(Long eventId);

    boolean existsByEvent_IdAndSeat_IdAndBooking_Status(
            Long eventId,
            Long seatId,
            BookingStatus status
    );

    List<BookingDetail> findByEvent_IdAndBooking_Status(
            Long eventId,
            BookingStatus status
    );

    Optional<BookingDetail> findByIdAndBooking_Id(
            Long detailId,
            Long bookingId
    );

    @EntityGraph(attributePaths = {"seat", "event"})
    List<BookingDetail> findByBooking_Id(Long bookingId);

    boolean existsBySeat_Id(Long seatId);
}