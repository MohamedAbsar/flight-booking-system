package com.flightbooking.service;

import com.flightbooking.dto.FlightRequest;
import com.flightbooking.dto.FlightResponse;
import com.flightbooking.exception.ApiException;
import com.flightbooking.model.Flight;
import com.flightbooking.repository.FlightRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FlightService {

    private final FlightRepository flightRepository;

    /** Strategy map of Comparators; each one is a method reference or a lambda. */
    private static final Map<String, Comparator<Flight>> SORTERS = new HashMap<>();

    static {
        SORTERS.put("price", Comparator.comparing(Flight::getPrice));
        SORTERS.put("departure", Comparator.comparing(Flight::getDepartureTime));
        SORTERS.put("duration", Comparator.comparing(
                (Flight f) -> Duration.between(f.getDepartureTime(), f.getArrivalTime())));
    }

    @Transactional
    public FlightResponse create(FlightRequest r) {
        if (!r.arrivalTime().isAfter(r.departureTime())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Arrival must be after departure");
        }
        String number = r.flightNumber().toUpperCase();
        if (flightRepository.existsByFlightNumber(number)) {
            throw new ApiException(HttpStatus.CONFLICT, "Flight number already exists");
        }
        Flight flight = Flight.builder()
                .flightNumber(number)
                .origin(r.origin().toUpperCase())
                .destination(r.destination().toUpperCase())
                .departureTime(r.departureTime())
                .arrivalTime(r.arrivalTime())
                .price(r.price())
                .totalSeats(r.totalSeats())
                .availableSeats(r.totalSeats())
                .build();
        return FlightResponse.from(flightRepository.save(flight));
    }

    @Transactional(readOnly = true)
    public List<FlightResponse> search(String origin, String destination, LocalDate date,
                                       BigDecimal maxPrice, String sortBy) {
        // Predicate<T> (built-in functional interface) written as a lambda
        Predicate<Flight> withinBudget = f -> maxPrice == null || f.getPrice().compareTo(maxPrice) <= 0;

        // Optional chain: unknown or missing sortBy falls back to "departure"
        Comparator<Flight> comparator = Optional.ofNullable(sortBy)
                .map(String::toLowerCase)
                .map(SORTERS::get)
                .orElse(SORTERS.get("departure"));

        return flightRepository.search(origin.toUpperCase(), destination.toUpperCase(),
                        date.atStartOfDay(), date.plusDays(1).atStartOfDay())
                .stream()
                .filter(withinBudget)
                .sorted(comparator)
                .map(FlightResponse::from)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public FlightResponse get(Long id) {
        return flightRepository.findById(id)
                .map(FlightResponse::from)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Flight not found"));
    }
}
