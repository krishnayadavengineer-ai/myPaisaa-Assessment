package com.mypaisaa.busbooking.dto;

import lombok.Data;
import java.time.LocalDate;
import java.util.List;

@Data
public class BookingResponseDTO {
    private Long id;
    private String bookingRef;
    private LocalDate travelDate;
    private String mobileNumber;
    private boolean isBoarded;
    private List<String> seats;
}
