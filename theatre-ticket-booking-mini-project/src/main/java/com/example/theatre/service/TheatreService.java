package com.example.theatre.service;

import com.example.theatre.entity.TheatreBooking;
import com.example.theatre.repository.TheatreRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDate;
import java.util.List;

@Service
public class TheatreService {
    private final TheatreRepository repository;

    public TheatreService(TheatreRepository repository) {
        this.repository = repository;
    }

    public List<TheatreBooking> getAll(LocalDate showDate, String movieName, String customerName) {
        boolean hasMovie = movieName != null && !movieName.isBlank();
        boolean hasCustomer = customerName != null && !customerName.isBlank();
        String movie = hasMovie ? movieName.trim() : null;
        String customer = hasCustomer ? customerName.trim() : null;

        if (showDate != null && hasMovie && hasCustomer)
            return repository.findByShowDateAndMovieNameIgnoreCaseAndCustomerNameIgnoreCase(showDate, movie, customer);
        if (showDate != null && hasMovie) return repository.findByShowDateAndMovieNameIgnoreCase(showDate, movie);
        if (showDate != null && hasCustomer) return repository.findByShowDateAndCustomerNameIgnoreCase(showDate, customer);
        if (hasMovie && hasCustomer) return repository.findByMovieNameIgnoreCaseAndCustomerNameIgnoreCase(movie, customer);
        if (showDate != null) return repository.findByShowDate(showDate);
        if (hasMovie) return repository.findByMovieNameIgnoreCase(movie);
        if (hasCustomer) return repository.findByCustomerNameIgnoreCase(customer);
        return repository.findAll();
    }

    public TheatreBooking getById(Long id) {
        return repository.findById(id).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Booking not found: " + id));
    }

    public TheatreBooking create(TheatreBooking booking) {
        booking.setBookingId(null);
        calculateAndValidateTotal(booking);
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
        calculateAndValidateTotal(booking);
        return repository.save(booking);
    }

    private void calculateAndValidateTotal(TheatreBooking booking) {
        if (booking.getSeatsBooked() == null || booking.getSeatsBooked() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Seats booked must be greater than zero");
        }
        if (booking.getUnitPrice() == null || booking.getUnitPrice().signum() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Ticket price must be greater than zero");
        }
        booking.setTotalAmount(booking.getUnitPrice().multiply(
                java.math.BigDecimal.valueOf(booking.getSeatsBooked())));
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
