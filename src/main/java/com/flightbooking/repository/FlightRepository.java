package com.flightbooking.repository;

import com.flightbooking.model.Flight;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface FlightRepository extends JpaRepository<Flight, Long> {

    boolean existsByFlightNumber(String flightNumber);

    /** SELECT ... FOR UPDATE: serialises concurrent bookings on the same flight. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select f from Flight f where f.id = :id")
    Optional<Flight> findByIdForUpdate(@Param("id") Long id);

    @Query("""
            select f from Flight f
            where f.origin = :origin and f.destination = :destination
              and f.departureTime >= :start and f.departureTime < :end
              and f.availableSeats > 0
            order by f.departureTime
            """)
    List<Flight> search(@Param("origin") String origin,
                        @Param("destination") String destination,
                        @Param("start") LocalDateTime start,
                        @Param("end") LocalDateTime end);
}
