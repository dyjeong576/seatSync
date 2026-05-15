package com.seatsync.reservation.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public record ReservationCreateRequest(
        @Schema(description = "예약할 공간 ID", example = "1")
        @NotNull Long spaceId,
        @Schema(description = "예약 시작 일시", example = "2026-05-16T09:00:00")
        @NotNull @Future LocalDateTime startAt,
        @Schema(description = "예약 종료 일시", example = "2026-05-16T10:00:00")
        @NotNull @Future LocalDateTime endAt,
        @Schema(description = "예약자 이름", example = "홍길동")
        @NotBlank String reserverName
) {
}
