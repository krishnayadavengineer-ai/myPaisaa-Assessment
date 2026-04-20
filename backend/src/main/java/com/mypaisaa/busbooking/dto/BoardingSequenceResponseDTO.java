package com.mypaisaa.busbooking.dto;

import lombok.Data;
import java.util.List;

@Data
public class BoardingSequenceResponseDTO {
    private int sequenceNumber;
    private String bookingRef;
    private List<String> seatsSelected;
    private String mobileIconLink;
    private boolean isBoarded;
}
