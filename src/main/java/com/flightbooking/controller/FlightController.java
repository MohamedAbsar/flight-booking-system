package com.flightbooking.controller;

import com.flightbooking.dto.FlightResponse;
import com.flightbooking.service.FlightService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/flights")
@RequiredArgsConstructor
public class FlightController {

    private final FlightService flightService;

    /** Optional filters: maxPrice, sortBy = price | departure | duration. */
    @GetMapping("/search")
    public List<FlightResponse> search(@RequestParam String origin,
                                       @RequestParam String destination,
                                       @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                                       @RequestParam(required = false) BigDecimal maxPrice,
                                       @RequestParam(required = false) String sortBy) {
        return flightService.search(origin, destination, date, maxPrice, sortBy);
    }

    @GetMapping("/{id}")
    public FlightResponse get(@PathVariable Long id) {
        return flightService.get(id);
    }
}
