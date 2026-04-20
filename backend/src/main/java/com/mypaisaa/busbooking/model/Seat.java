package com.mypaisaa.busbooking.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "seats")
@Data
@NoArgsConstructor
public class Seat {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String seatLabel; // e.g., A1, D15

    @Column(nullable = false)
    private int rowNum; // 1 to 15

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "booking_id", nullable = false)
    private Booking booking;

    public Seat(String seatLabel, int rowNum) {
        this.seatLabel = seatLabel;
        this.rowNum = rowNum;
    }
}
