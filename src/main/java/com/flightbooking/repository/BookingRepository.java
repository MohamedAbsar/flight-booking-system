package com.flightbooking.repository;

import com.flightbooking.model.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    List<Booking> findByUserEmailOrderByCreatedAtDesc(String email);

    Optional<Booking> findByIdAndUserEmail(Long id, String email);

    /** join fetch avoids an N+1 query when reports read booking.getFlight(). */
    @Query("select b from Booking b join fetch b.flight")
    List<Booking> findAllWithFlight();
}
