package com.seatify.repository;

import com.seatify.entity.SeatSection;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SeatSectionRepo extends JpaRepository<SeatSection, Long> {

    List<SeatSection> findByVenue_IdOrderByDisplayOrderAsc(Long venueId);

    boolean existsByVenue_IdAndNameIgnoreCase(Long venueId, String name);
}