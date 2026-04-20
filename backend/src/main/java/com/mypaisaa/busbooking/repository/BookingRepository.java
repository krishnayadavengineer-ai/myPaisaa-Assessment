package com.mypaisaa.busbooking.repository;

import com.mypaisaa.busbooking.model.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByTravelDate(LocalDate travelDate);
    List<Booking> findByMobileNumberAndTravelDate(String mobileNumber, LocalDate travelDate);
    boolean existsByBookingRef(String bookingRef);
}
