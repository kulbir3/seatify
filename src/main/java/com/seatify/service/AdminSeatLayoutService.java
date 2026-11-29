package com.seatify.service;

import com.seatify.entity.Seat;
import com.seatify.entity.SeatSection;
import com.seatify.entity.Venue;
import com.seatify.repository.SeatRepo;
import com.seatify.repository.SeatSectionRepo;
import com.seatify.repository.VenueRepo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class AdminSeatLayoutService {

    private final SeatSectionRepo sectionRepo;
    private final VenueRepo venueRepo;
    private final SeatRepo seatRepo;

    public AdminSeatLayoutService(
            SeatSectionRepo sectionRepo,
            VenueRepo venueRepo,
            SeatRepo seatRepo) {

        this.sectionRepo = sectionRepo;
        this.venueRepo = venueRepo;
        this.seatRepo = seatRepo;
    }

    public List<SeatSection> getSectionsByVenue(Long venueId) {
        if (!venueRepo.existsById(venueId)) {
            throw new IllegalArgumentException("Venue not found.");
        }

        return sectionRepo.findByVenue_IdOrderByDisplayOrderAsc(venueId);
    }

    public Venue getVenue(Long venueId) {
        return venueRepo.findById(venueId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Venue not found."));
    }

    public long getSeatCount(Long sectionId) {
        return seatRepo.countBySection_Id(sectionId);
    }

    public void addSection(Long venueId, SeatSection section, Integer totalSeats) {

        Venue venue = getVenue(venueId);

        long existingSeats = seatRepo.countBySection_Venue_Id(venueId);

        if (existingSeats + totalSeats > venue.getCapacity()) {
            throw new IllegalArgumentException(
                    "Cannot add seats. Maximum venue capacity is "
                            + venue.getCapacity() + ". Existing seats: "
                            + existingSeats + "."
            );
        }

        if (section.getName() == null || section.getName().isBlank()) {
            throw new IllegalArgumentException("Section name is required.");
        }

        if (section.getSectionType() == null) {
            throw new IllegalArgumentException("Please select a section type.");
        }

        if (section.getDefaultPrice() == null ||
                section.getDefaultPrice().signum() <= 0) {
            throw new IllegalArgumentException("Price must be greater than zero.");
        }

        if (totalSeats == null || totalSeats < 1 || totalSeats > 500) {
            throw new IllegalArgumentException(
                    "Total seats must be between 1 and 500.");
        }

        String name = section.getName().trim();

        if (sectionRepo.existsByVenue_IdAndNameIgnoreCase(venueId, name)) {
            throw new IllegalArgumentException(
                    "A section with this name already exists in this venue.");
        }

        if (section.getDisplayOrder() == null ||
                section.getDisplayOrder() < 0) {
            section.setDisplayOrder(0);
        }

        if (section.getLayoutX() == null) {
            section.setLayoutX(0);
        }

        if (section.getLayoutY() == null) {
            section.setLayoutY(0);
        }

        section.setName(name);
        section.setVenue(venue);

        SeatSection savedSection = sectionRepo.save(section);

        int seatsPerRow = 20;

        for (int i = 0; i < totalSeats; i++) {

            int row = i / seatsPerRow;
            int column = (i % seatsPerRow) + 1;

            Seat seat = new Seat();

            seat.setSection(savedSection);
            seat.setRowName(String.valueOf((char) ('A' + row)));
            seat.setSeatNumber(String.valueOf(column));
            seat.setGridRow(row + 1);
            seat.setGridColumn(column);
            seat.setPrice(savedSection.getDefaultPrice());
            seat.setSeatType(Seat.EventSeat.REGULAR);

            seatRepo.save(seat);
        }
    }
}