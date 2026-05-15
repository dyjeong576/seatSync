package com.seatsync.reservation.controller;

import com.seatsync.reservation.dto.ReservationCreateRequest;
import com.seatsync.reservation.dto.ReservationResponse;
import com.seatsync.reservation.service.ReservationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reservations")
@Tag(name = "Reservations", description = "공간 예약 API")
public class ReservationController {

    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @Operation(summary = "예약 생성", description = "공간과 예약 시간대를 지정해 예약을 생성합니다. 같은 공간의 겹치는 확정 예약은 허용하지 않습니다.")
    @PostMapping
    public ResponseEntity<ReservationResponse> create(@Valid @RequestBody ReservationCreateRequest request) {
        ReservationResponse response = reservationService.create(request);
        return ResponseEntity.created(URI.create("/api/reservations/" + response.id())).body(response);
    }

    @Operation(summary = "예약 목록 조회", description = "공간 ID와 조회 기간을 기준으로 예약 목록을 조회합니다.")
    @GetMapping
    public List<ReservationResponse> findBySpaceAndPeriod(
            @Parameter(description = "조회할 공간 ID", example = "1") @RequestParam Long spaceId,
            @Parameter(description = "조회 시작 일시", example = "2026-05-16T09:00:00") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @Parameter(description = "조회 종료 일시", example = "2026-05-16T18:00:00") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to
    ) {
        return reservationService.findBySpaceAndPeriod(spaceId, from, to);
    }

    @Operation(summary = "예약 취소", description = "예약 ID로 예약을 취소합니다.")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancel(@Parameter(description = "취소할 예약 ID", example = "1") @PathVariable Long id) {
        reservationService.cancel(id);
        return ResponseEntity.noContent().build();
    }
}
