package com.seatsync.reservation.repository;

import com.seatsync.reservation.domain.Reservation;
import com.seatsync.reservation.domain.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    boolean existsBySpace_IdAndStatusAndStartAtLessThanAndEndAtGreaterThan(
            Long spaceId,
            ReservationStatus status,
            java.time.LocalDateTime endAt,
            java.time.LocalDateTime startAt
    );
}
