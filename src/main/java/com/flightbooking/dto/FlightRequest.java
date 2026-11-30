package com.flightbooking.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record FlightRequest(
        @NotBlank @Size(max = 10) String flightNumber,
        @NotBlank @Pattern(regexp = "[A-Za-z]{3}", message = "must be a 3-letter airport code") String origin,
        @NotBlank @Pattern(regexp = "[A-Za-z]{3}", message = "must be a 3-letter airport code") String destination,
        @NotNull @Future LocalDateTime departureTime,
        @NotNull LocalDateTime arrivalTime,
        @NotNull @DecimalMin("1.00") BigDecimal price,
        @Min(1) @Max(600) int totalSeats) {
}
