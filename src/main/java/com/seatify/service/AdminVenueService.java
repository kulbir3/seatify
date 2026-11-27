package com.seatify.service;

import com.seatify.entity.Venue;
import com.seatify.repository.EventRepo;
import com.seatify.repository.SeatRepo;
import com.seatify.repository.VenueRepo;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AdminVenueService {

    private final VenueRepo venueRepo;
    private final EventRepo eventRepo;
    private final SeatRepo seatRepo;

    public AdminVenueService(
            VenueRepo venueRepo,
            EventRepo eventRepo,
            SeatRepo seatRepo) {
        this.venueRepo = venueRepo;
        this.eventRepo = eventRepo;
        this.seatRepo = seatRepo;
    }

    public List<Venue> getAllVenues() {
        return venueRepo.findAll();
    }

    public Venue getVenueById(Long id) {
        return venueRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Venue not found"));
    }

    public void addVenue(Venue venue) {
        validateVenue(venue);

        if (venueRepo.existsByNameIgnoreCase(venue.getName().trim())) {
            throw new IllegalArgumentException("A venue with this name already exists.");
        }

        venue.setName(venue.getName().trim());
        venue.setAddress(venue.getAddress().trim());
        venue.setCity(venue.getCity().trim());

        venueRepo.save(venue);
    }

    public void updateVenue(Long id, Venue updatedVenue) {
        validateVenue(updatedVenue);

        Venue venue = getVenueById(id);

        if (venueRepo.existsByNameIgnoreCaseAndIdNot(
                updatedVenue.getName().trim(), id)) {
            throw new IllegalArgumentException("A venue with this name already exists.");
        }

        venue.setName(updatedVenue.getName().trim());
        venue.setAddress(updatedVenue.getAddress().trim());
        venue.setCity(updatedVenue.getCity().trim());
        venue.setCapacity(updatedVenue.getCapacity());

        venueRepo.save(venue);
    }

    public void deleteVenue(Long id) {
        Venue venue = getVenueById(id);

        if (eventRepo.existsByVenue_Id(id)) {
            throw new IllegalArgumentException(
                    "Cannot delete this venue because events are assigned to it.");
        }

        if (seatRepo.existsBySection_Venue_Id(id)) {
            throw new IllegalArgumentException(
                    "Cannot delete this venue because it has seats.");
        }

        venueRepo.delete(venue);
    }

    private void validateVenue(Venue venue) {
        if (venue.getName() == null || venue.getName().isBlank()) {
            throw new IllegalArgumentException("Venue name is required.");
        }

        if (venue.getAddress() == null || venue.getAddress().isBlank()) {
            throw new IllegalArgumentException("Address is required.");
        }

        if (venue.getCity() == null || venue.getCity().isBlank()) {
            throw new IllegalArgumentException("City is required.");
        }

        if (venue.getCapacity() == null || venue.getCapacity() <= 0) {
            throw new IllegalArgumentException("Capacity must be greater than zero.");
        }
    }
}