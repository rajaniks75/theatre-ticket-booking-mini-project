package com.example.theatre.repository;

import com.example.theatre.entity.TheatreBooking;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;

public interface TheatreBookingRepository extends JpaRepository<TheatreBooking, Long> {
    List<TheatreBooking> findByShowDate(LocalDate showDate);
    List<TheatreBooking> findByMovieNameIgnoreCase(String movieName);
    List<TheatreBooking> findByCustomerNameIgnoreCase(String customerName);
    List<TheatreBooking> findByShowDateAndMovieNameIgnoreCaseAndCustomerNameIgnoreCase(
            LocalDate showDate, String movieName, String customerName);
}
