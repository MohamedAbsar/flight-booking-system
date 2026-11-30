package com.flightbooking.rule;

import com.flightbooking.exception.ApiException;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;

public final class BookingRules {

    public static final BookingRule NOT_DEPARTED = (flight, seats) -> {
        if (flight.getDepartureTime().isBefore(LocalDateTime.now())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Flight has already departed");
        }
    };

    public static final BookingRule SEATS_AVAILABLE = (flight, seats) -> {
        if (flight.getAvailableSeats() < seats) {
            throw new ApiException(HttpStatus.CONFLICT,
                    "Only " + flight.getAvailableSeats() + " seat(s) left on this flight");
        }
    };

    /** Rules composed with the default method and(). */
    public static final BookingRule DEFAULT = NOT_DEPARTED.and(SEATS_AVAILABLE);

    private BookingRules() {
    }
}
