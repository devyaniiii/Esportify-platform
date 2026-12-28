package com.esportify.backend.repository;

import com.esportify.backend.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BookingRepository
        extends JpaRepository<Booking, Long> {

    boolean existsByTeamIdAndScrimIdAndStatus(
            Long teamId,
            Long scrimId,
            String status
    );

    List<Booking> findByTeamIdOrderByBookedAtDesc(
            Long teamId
    );

    List<Booking> findByScrimIdAndStatus(
            Long scrimId,
            String status
    );

    @Query("SELECT b.scrimId FROM Booking b " +
           "WHERE b.bookingId = :bookingId")
    Optional<Long> findScrimIdByBookingId(
            @Param("bookingId") Long bookingId
    );
}