package com.example.theatre.service;

import com.example.theatre.entity.TheatreBooking;
import com.example.theatre.repository.TheatreBookingRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDate;
import java.util.List;

@Service
public class TheatreService {
    private final TheatreBookingRepository repository;

    public TheatreService(TheatreBookingRepository repository) {
        this.repository = repository;
    }

    public List<TheatreBooking> getAll(LocalDate showDate, String movieName, String customerName) {
        if (showDate != null && movieName != null && !movieName.isBlank()
                && customerName != null && !customerName.isBlank()) {
            return repository.findByShowDateAndMovieNameIgnoreCaseAndCustomerNameIgnoreCase(
                    showDate, movieName.trim(), customerName.trim());
        }
        if (showDate != null) return repository.findByShowDate(showDate);
        if (movieName != null && !movieName.isBlank()) return repository.findByMovieNameIgnoreCase(movieName.trim());
        if (customerName != null && !customerName.isBlank()) return repository.findByCustomerNameIgnoreCase(customerName.trim());
        return repository.findAll();
    }

    public TheatreBooking getById(Long id) {
        return repository.findById(id).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Booking not found: " + id));
    }

    public TheatreBooking create(TheatreBooking booking) {
        booking.setBookingId(null);
        booking.calculateTotal();
        return repository.save(booking);
    }

    public TheatreBooking update(Long id, TheatreBooking input) {
        TheatreBooking booking = getById(id);
        booking.setCustomerName(input.getCustomerName());
        booking.setMovieName(input.getMovieName());
        booking.setShowDate(input.getShowDate());
        booking.setShowTime(input.getShowTime());
        booking.setSeatsBooked(input.getSeatsBooked());
        booking.setUnitPrice(input.getUnitPrice());
        booking.calculateTotal();
        return repository.save(booking);
    }

    public void delete(Long id) {
        repository.delete(getById(id));
    }

    public List<TheatreBooking> byDate(LocalDate date) {
        return repository.findByShowDate(date);
    }

    public List<TheatreBooking> byMovie(String movie) {
        return repository.findByMovieNameIgnoreCase(movie.trim());
    }

    public List<TheatreBooking> byCustomer(String customer) {
        return repository.findByCustomerNameIgnoreCase(customer.trim());
    }
}
