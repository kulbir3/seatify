package com.seatify.repository;

import com.seatify.entity.Seat;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface SeatRepo extends JpaRepository<Seat, Long> {

    List<Seat> findBySection_Venue_IdOrderBySection_DisplayOrderAscGridRowAscGridColumnAsc(Long venueId);

    boolean existsBySection_Venue_Id(Long venueId);

    List<Seat> findByIdInAndSection_Venue_Id(List<Long> ids, Long venueId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT s FROM Seat s
        WHERE s.id IN :ids
        AND s.section.venue.id = :venueId
        ORDER BY s.id
        """)
    List<Seat> findByIdsAndVenueWithLock(
            @Param("ids") List<Long> ids,
            @Param("venueId") Long venueId
    );

    long countBySection_Id(Long sectionId);

    List<Seat> findBySection_IdOrderByGridRowAscGridColumnAsc(Long sectionId);

    boolean existsBySection_IdAndRowNameAndSeatNumber(
            Long sectionId, String rowName, String seatNumber);

    long countBySection_Venue_Id(Long venueId);

    boolean existsByIdAndSection_Id(Long seatId, Long sectionId);


}