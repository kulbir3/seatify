package com.seatify.service;

import com.seatify.entity.Seat;
import com.seatify.entity.SeatSection;
import com.seatify.repository.SeatRepo;
import com.seatify.repository.SeatSectionRepo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.seatify.repository.BookingDetailRepo;

import java.util.List;

@Service
@Transactional
public class AdminSeatManagementService {

    private final SeatRepo seatRepo;
    private final SeatSectionRepo sectionRepo;
    private final BookingDetailRepo bookingDetailRepo;

    public AdminSeatManagementService(
            SeatRepo seatRepo,
            SeatSectionRepo sectionRepo, BookingDetailRepo bookingDetailRepo) {
        this.seatRepo = seatRepo;
        this.sectionRepo = sectionRepo;
        this.bookingDetailRepo = bookingDetailRepo;
    }

    public List<Seat> getSeats(Long sectionId) {
        getSection(sectionId);
        return seatRepo.findBySection_IdOrderByGridRowAscGridColumnAsc(sectionId);
    }

    public SeatSection getSection(Long sectionId) {
        return sectionRepo.findById(sectionId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Section not found."));
    }

    public void addSeat(Long sectionId, Seat seat) {

        SeatSection section = getSection(sectionId);

        if (seat.getRowName() == null || seat.getRowName().isBlank()) {
            throw new IllegalArgumentException("Row name is required.");
        }

        if (seat.getSeatNumber() == null || seat.getSeatNumber().isBlank()) {
            throw new IllegalArgumentException("Seat number is required.");
        }

        if (seat.getSeatType() == null) {
            throw new IllegalArgumentException("Please select a seat type.");
        }

        if (seat.getPrice() == null || seat.getPrice().signum() <= 0) {
            throw new IllegalArgumentException("Price must be greater than zero.");
        }

        String rowName = seat.getRowName().trim().toUpperCase();
        String seatNumber = seat.getSeatNumber().trim();

        if (seatRepo.existsBySection_IdAndRowNameAndSeatNumber(
                sectionId, rowName, seatNumber)) {
            throw new IllegalArgumentException("This seat already exists.");
        }

        int gridRow = seat.getGridRow() == null
                ? 1 : seat.getGridRow();

        int gridColumn = seat.getGridColumn() == null
                ? 1 : seat.getGridColumn();

        if (gridRow < 1 || gridColumn < 1) {
            throw new IllegalArgumentException("Grid positions must be positive.");
        }

        seat.setRowName(rowName);
        seat.setSeatNumber(seatNumber);
        seat.setSection(section);
        seat.setGridRow(gridRow);
        seat.setGridColumn(gridColumn);

        seatRepo.save(seat);
    }

    public void deleteSeat(Long sectionId, Long seatId) {

        SeatSection section = getSection(sectionId);

        Seat seat = seatRepo.findById(seatId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Seat not found."));

        if (!seat.getSection().getId().equals(section.getId())) {
            throw new IllegalArgumentException(
                    "Seat does not belong to this section.");
        }

        if (bookingDetailRepo.existsBySeat_Id(seatId)) {
            throw new IllegalArgumentException(
                    "Cannot delete this seat because it has booking records.");
        }

        seatRepo.delete(seat);
    }
}