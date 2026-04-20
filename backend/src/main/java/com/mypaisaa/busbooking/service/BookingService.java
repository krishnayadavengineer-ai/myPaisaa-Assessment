package com.mypaisaa.busbooking.service;

import com.mypaisaa.busbooking.dto.BoardingSequenceResponseDTO;
import com.mypaisaa.busbooking.dto.BookingRequestDTO;
import com.mypaisaa.busbooking.dto.BookingResponseDTO;
import com.mypaisaa.busbooking.model.Booking;
import com.mypaisaa.busbooking.model.Seat;
import com.mypaisaa.busbooking.repository.BookingRepository;
import com.mypaisaa.busbooking.repository.SeatRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class BookingService {

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private SeatRepository seatRepository;

    @Transactional
    public BookingResponseDTO createBooking(BookingRequestDTO request) {
        // Validate max 6 seats per mobile number per day
        List<Booking> existingBookings = bookingRepository.findByMobileNumberAndTravelDate(
                request.getMobileNumber(), request.getTravelDate());
        
        int alreadyBookedSeatsCount = existingBookings.stream()
                .mapToInt(b -> b.getSeats().size())
                .sum();
                
        if (alreadyBookedSeatsCount + request.getSeats().size() > 6) {
            throw new IllegalArgumentException("Maximum 6 seats can be booked per mobile number per day.");
        }

        Booking booking = new Booking();
        String ref = generateUniqueBookingRef();
        booking.setBookingRef(ref);
        booking.setTravelDate(request.getTravelDate());
        booking.setMobileNumber(request.getMobileNumber());
        booking.setBoarded(false);

        List<Seat> seats = request.getSeats().stream().map(seatLabel -> {
            int rowNum = extractRowNumber(seatLabel);
            Seat seat = new Seat(seatLabel, rowNum);
            seat.setBooking(booking);
            return seat;
        }).collect(Collectors.toList());

        booking.setSeats(seats);
        
        Booking savedBooking = bookingRepository.save(booking);
        return mapToResponseDTO(savedBooking);
    }
    
    @Transactional
    public BookingResponseDTO updateBooking(Long id, BookingRequestDTO request) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Booking not found."));

        // Removing existing seats to update with new ones
        booking.getSeats().clear();

        List<Seat> newSeats = request.getSeats().stream().map(seatLabel -> {
            int rowNum = extractRowNumber(seatLabel);
            Seat seat = new Seat(seatLabel, rowNum);
            seat.setBooking(booking);
            return seat;
        }).collect(Collectors.toList());

        booking.getSeats().addAll(newSeats);
        booking.setTravelDate(request.getTravelDate());
        booking.setMobileNumber(request.getMobileNumber());

        Booking savedBooking = bookingRepository.save(booking);
        return mapToResponseDTO(savedBooking);
    }

    public List<BookingResponseDTO> getBookingsByDate(LocalDate date) {
        return bookingRepository.findByTravelDate(date).stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public void markAsBoarded(Long id) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Booking not found."));
        booking.setBoarded(true);
        bookingRepository.save(booking);
    }

    /**
     * Optimal Boarding Sequence Logic:
     * Sort groups by their minimum row number in DESCENDING order.
     * The further back their most forward seat is, the less blocking they cause.
     */
    public List<BoardingSequenceResponseDTO> getOptimalBoardingSequence(LocalDate date) {
        List<Booking> bookings = bookingRepository.findByTravelDate(date);
        
        // Exclude already boarded? The requirement says "A list of bookings... with action to mark whether boarded"
        // It's useful to show the order of all bookings.
        
        List<Booking> sortedBookings = bookings.stream().sorted((b1, b2) -> {
            int minRowB1 = b1.getSeats().stream().mapToInt(Seat::getRowNum).min().orElse(1);
            int minRowB2 = b2.getSeats().stream().mapToInt(Seat::getRowNum).min().orElse(1);
            return Integer.compare(minRowB2, minRowB1); // descending
        }).collect(Collectors.toList());

        List<BoardingSequenceResponseDTO> responseList = new ArrayList<>();
        int seq = 1;
        for (Booking b : sortedBookings) {
            BoardingSequenceResponseDTO dto = new BoardingSequenceResponseDTO();
            dto.setSequenceNumber(seq++);
            dto.setBookingRef(b.getBookingRef());
            dto.setSeatsSelected(b.getSeats().stream().map(Seat::getSeatLabel).collect(Collectors.toList()));
            dto.setMobileIconLink(b.getMobileNumber());
            dto.setBoarded(b.isBoarded());
            responseList.add(dto);
        }
        
        return responseList;
    }

    private String generateUniqueBookingRef() {
        String ref;
        do {
            ref = String.format("%03d", (int) (Math.random() * 900) + 100); // Simple 3 digit for matching example
        } while (bookingRepository.existsByBookingRef(ref));
        return ref;
    }

    private int extractRowNumber(String seatLabel) {
        // Assuming seatLabel is something like 'A1' or 'D15'
        String rowStr = seatLabel.replaceAll("[a-zA-Z]", "");
        return Integer.parseInt(rowStr);
    }

    private BookingResponseDTO mapToResponseDTO(Booking booking) {
        BookingResponseDTO dto = new BookingResponseDTO();
        dto.setId(booking.getId());
        dto.setBookingRef(booking.getBookingRef());
        dto.setTravelDate(booking.getTravelDate());
        dto.setMobileNumber(booking.getMobileNumber());
        dto.setBoarded(booking.isBoarded());
        dto.setSeats(booking.getSeats().stream().map(Seat::getSeatLabel).collect(Collectors.toList()));
        return dto;
    }
}
