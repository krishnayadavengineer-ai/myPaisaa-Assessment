package com.mypaisaa.busbooking.dto;

import lombok.Data;
import java.time.LocalDate;
import java.util.List;

@Data
public class BookingRequestDTO {
    private LocalDate travelDate;
    private String mobileNumber;
    private List<String> seats;
}
