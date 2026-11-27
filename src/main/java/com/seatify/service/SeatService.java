package com.seatify.service;

import com.seatify.entity.Seat;
import com.seatify.entity.SeatSection;
import com.seatify.repository.SeatRepo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;
import java.util.stream.Collectors;

@Service
@Transactional
public class SeatService {

    private final SeatRepo seatRepo;

    public SeatService(SeatRepo seatRepo) {
        this.seatRepo = seatRepo;
    }

    public List<Seat> getSeatsByVenueId(Long venueId) {
        return seatRepo.findBySection_Venue_IdOrderBySection_DisplayOrderAscGridRowAscGridColumnAsc(venueId);
    }

    public Map<SeatSection, List<Seat>> getSeatsGroupedBySection(Long venueId) {
        List<Seat> seats = getSeatsByVenueId(venueId);

        return seats.stream()
                .collect(Collectors.groupingBy(
                        Seat::getSection,
                        LinkedHashMap::new,
                        Collectors.toList()
                ));
    }
}