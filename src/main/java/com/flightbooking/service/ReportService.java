package com.flightbooking.service;

import com.flightbooking.model.Booking;
import com.flightbooking.model.BookingStatus;
import com.flightbooking.repository.BookingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/** Admin reports built entirely with the Streams API and Collectors. */
@Service
@RequiredArgsConstructor
public class ReportService {

    private static final Predicate<Booking> CONFIRMED = b -> b.getStatus() == BookingStatus.CONFIRMED;
    private static final Function<Booking, String> ROUTE =
            b -> b.getFlight().getOrigin() + "-" + b.getFlight().getDestination();

    private final BookingRepository bookingRepository;

    /** Revenue per route: filter -> groupingBy -> mapping -> reducing. */
    @Transactional(readOnly = true)
    public Map<String, BigDecimal> revenueByRoute() {
        return bookingRepository.findAllWithFlight().stream()
                .filter(CONFIRMED)
                .collect(Collectors.groupingBy(ROUTE, TreeMap::new,
                        Collectors.mapping(Booking::getTotalPrice,
                                Collectors.reducing(BigDecimal.ZERO, BigDecimal::add))));
    }

    /** Top N routes by seats sold: groupingBy -> sorted -> limit -> toMap. */
    @Transactional(readOnly = true)
    public Map<String, Integer> busiestRoutes(int limit) {
        return bookingRepository.findAllWithFlight().stream()
                .filter(CONFIRMED)
                .collect(Collectors.groupingBy(ROUTE, Collectors.summingInt(Booking::getSeats)))
                .entrySet().stream()
                .sorted((a, b) -> b.getValue().compareTo(a.getValue()))
                .limit(limit)
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue,
                        (a, b) -> a, LinkedHashMap::new));
    }
}
