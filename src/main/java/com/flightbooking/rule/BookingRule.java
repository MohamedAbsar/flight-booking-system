package com.flightbooking.rule;

import com.flightbooking.model.Flight;

/**
 * Java 8 concepts: custom @FunctionalInterface (one abstract method) with a default method.
 * Every rule is a lambda, and rules are chained with and().
 */
@FunctionalInterface
public interface BookingRule {

    void validate(Flight flight, int seats);

    default BookingRule and(BookingRule next) {
        return (flight, seats) -> {
            validate(flight, seats);
            next.validate(flight, seats);
        };
    }
}
