package com.example.theatre.controller;

import com.example.theatre.entity.TheatreBooking;
import com.example.theatre.service.TheatreService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/theatre-bookings")
public class TheatreController {
    private final TheatreService service;

    public TheatreController(TheatreService service) {
        this.service = service;
    }

    @GetMapping
    public List<TheatreBooking> getAll(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate showDate,
            @RequestParam(required = false) String movieName,
            @RequestParam(required = false) String customerName) {
        return service.getAll(showDate, movieName, customerName);
    }

    @GetMapping("/{id}")
    public TheatreBooking getById(@PathVariable Long id) {
        return service.getById(id);
    }

    @PostMapping
    public ResponseEntity<TheatreBooking> create(@Valid @RequestBody TheatreBooking booking) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(booking));
    }

    @PutMapping("/{id}")
    public TheatreBooking update(@PathVariable Long id, @Valid @RequestBody TheatreBooking booking) {
        return service.update(id, booking);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/reports/date")
    public List<TheatreBooking> reportByDate(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate showDate) {
        return service.byDate(showDate);
    }

    @GetMapping("/reports/movie")
    public List<TheatreBooking> reportByMovie(@RequestParam String movieName) {
        return service.byMovie(movieName);
    }

    @GetMapping("/reports/customer")
    public List<TheatreBooking> reportByCustomer(@RequestParam String customerName) {
        return service.byCustomer(customerName);
    }
}
