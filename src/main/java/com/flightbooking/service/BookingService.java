package com.flightbooking.service;

import com.flightbooking.dto.BookingRequest;
import com.flightbooking.dto.BookingResponse;
import com.flightbooking.dto.BookingSummary;
import com.flightbooking.exception.ApiException;
import com.flightbooking.model.AppUser;
import com.flightbooking.model.Booking;
import com.flightbooking.model.BookingStatus;
import com.flightbooking.model.Flight;
import com.flightbooking.repository.BookingRepository;
import com.flightbooking.repository.FlightRepository;
import com.flightbooking.repository.UserRepository;
import com.flightbooking.rule.BookingRules;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BookingService {

    private static final Predicate<Booking> IS_CONFIRMED = b -> b.getStatus() == BookingStatus.CONFIRMED;

    private final BookingRepository bookingRepository;
    private final FlightRepository flightRepository;
    private final UserRepository userRepository;

    /**
     * The flight row is locked (SELECT ... FOR UPDATE) for the whole transaction, so two users
     * racing for the last seats are serialised and overbooking is impossible.
     */
    @Transactional
    public BookingResponse book(String email, BookingRequest request) {
        AppUser user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "User not found"));
        Flight flight = flightRepository.findByIdForUpdate(request.flightId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Flight not found"));

        // Functional-interface rules (lambdas) composed with and()
        BookingRules.DEFAULT.validate(flight, request.seats());

        flight.setAvailableSeats(flight.getAvailableSeats() - request.seats());

        Booking booking = Booking.builder()
                .user(user)
                .flight(flight)
                .seats(request.seats())
                .totalPrice(flight.getPrice().multiply(BigDecimal.valueOf(request.seats())))
                .status(BookingStatus.CONFIRMED)
                .build();
        return BookingResponse.from(bookingRepository.save(booking));
    }

    @Transactional
    public BookingResponse cancel(String email, Long bookingId) {
        Booking booking = bookingRepository.findByIdAndUserEmail(bookingId, email)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Booking not found"));
        if (!IS_CONFIRMED.test(booking)) {
            throw new ApiException(HttpStatus.CONFLICT, "Booking is already cancelled");
        }

        Flight flight = flightRepository.findByIdForUpdate(booking.getFlight().getId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Flight not found"));
        flight.setAvailableSeats(flight.getAvailableSeats() + booking.getSeats());
        booking.setStatus(BookingStatus.CANCELLED);
        return BookingResponse.from(booking);
    }

    @Transactional(readOnly = true)
    public List<BookingResponse> myBookings(String email) {
        return bookingRepository.findByUserEmailOrderByCreatedAtDesc(email)
                .stream()
                .map(BookingResponse::from)
                .collect(Collectors.toList());
    }

    /** Stream pipeline: filter + map + reduce. */
    @Transactional(readOnly = true)
    public BookingSummary summary(String email) {
        List<Booking> all = bookingRepository.findByUserEmailOrderByCreatedAtDesc(email);

        long confirmed = all.stream().filter(IS_CONFIRMED).count();
        BigDecimal spent = all.stream()
                .filter(IS_CONFIRMED)
                .map(Booking::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new BookingSummary(all.size(), confirmed, spent);
    }
}
