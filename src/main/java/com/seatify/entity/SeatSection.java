package com.seatify.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "seat_sections")
@Getter
@Setter
public class SeatSection {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "venue_id", nullable = false)
    private Venue venue;

    @Column(nullable = false, length = 100)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SectionType sectionType = SectionType.GENERAL;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal defaultPrice;

    @Column(nullable = false)
    private Integer displayOrder = 0;

    @Column(name = "layout_x", nullable = false)
    private Integer layoutX = 0;

    @Column(name = "layout_y", nullable = false)
    private Integer layoutY = 0;

    public enum SectionType {
        GENERAL,
        VIP,
        FLOOR,
        LOWER,
        UPPER,
        BALCONY,
        NORTH,
        SOUTH,
        EAST,
        WEST
    }
}
