package com.example.theatre.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "theatre_bookings")
public class TheatreBooking {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long bookingId;

    @NotBlank(message = "Customer name is required")
    @Size(max = 100)
    @Column(nullable = false, length = 100)
    private String customerName;

    @NotBlank(message = "Movie name is required")
    @Size(max = 120)
    @Column(nullable = false, length = 120)
    private String movieName;

    @NotNull(message = "Show date is required")
    @FutureOrPresent(message = "Show date cannot be in the past")
    @Column(nullable = false)
    private LocalDate showDate;

    @NotBlank(message = "Show time is required")
    @Pattern(regexp = "^([01]\\d|2[0-3]):[0-5]\\d$", message = "Show time must use HH:mm format (example: 18:30)")
    @Column(nullable = false, length = 5)
    private String showTime;

    @NotNull(message = "Seats booked is required")
    @Min(value = 1, message = "Seats booked must be greater than zero")
    @Column(nullable = false)
    private Integer seatsBooked;

    @NotNull(message = "Unit price is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Ticket price must be greater than zero")
    @Digits(integer = 8, fraction = 2, message = "Ticket price can have up to 2 decimal places")
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal unitPrice;

    // Derived field: calculated by the service; clients must not send it.
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal totalAmount;

    public TheatreBooking() {}

    @PrePersist
    @PreUpdate
    public void calculateTotal() {
        if (seatsBooked != null && unitPrice != null) {
            totalAmount = unitPrice.multiply(BigDecimal.valueOf(seatsBooked));
        }
    }

    public Long getBookingId() { return bookingId; }
    public void setBookingId(Long bookingId) { this.bookingId = bookingId; }
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public String getMovieName() { return movieName; }
    public void setMovieName(String movieName) { this.movieName = movieName; }
    public LocalDate getShowDate() { return showDate; }
    public void setShowDate(LocalDate showDate) { this.showDate = showDate; }
    public String getShowTime() { return showTime; }
    public void setShowTime(String showTime) { this.showTime = showTime; }
    public Integer getSeatsBooked() { return seatsBooked; }
    public void setSeatsBooked(Integer seatsBooked) { this.seatsBooked = seatsBooked; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }
}
