package com.seatsync.reservation.dto;

import com.seatsync.reservation.domain.Reservation;
import com.seatsync.reservation.domain.ReservationStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

public record ReservationResponse(
        @Schema(description = "예약 ID", example = "1")
        Long id,
        @Schema(description = "예약된 공간 ID", example = "1")
        Long spaceId,
        @Schema(description = "예약 시작 일시", example = "2026-05-16T09:00:00")
        LocalDateTime startAt,
        @Schema(description = "예약 종료 일시", example = "2026-05-16T10:00:00")
        LocalDateTime endAt,
        @Schema(description = "예약자 이름", example = "홍길동")
        String reserverName,
        @Schema(description = "예약 상태", example = "CONFIRMED")
        ReservationStatus status
) {

    public static ReservationResponse from(Reservation reservation) {
        return new ReservationResponse(
                reservation.getId(),
                reservation.getSpace().getId(),
                reservation.getStartAt(),
                reservation.getEndAt(),
                reservation.getReserverName(),
                reservation.getStatus()
        );
    }
}
