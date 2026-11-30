package com.flightbooking.dto;

import com.flightbooking.model.Booking;
import com.flightbooking.model.BookingStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record BookingResponse(
        Long id,
        String flightNumber,
        String route,
        int seats,
        BigDecimal totalPrice,
        BookingStatus status,
        LocalDateTime createdAt) {

    public static BookingResponse from(Booking b) {
        var f = b.getFlight();
        return new BookingResponse(b.getId(), f.getFlightNumber(),
                f.getOrigin() + " -> " + f.getDestination(),
                b.getSeats(), b.getTotalPrice(), b.getStatus(), b.getCreatedAt());
    }
}
