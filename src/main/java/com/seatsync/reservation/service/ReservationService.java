package com.seatsync.reservation.service;

import com.seatsync.common.error.BadRequestException;
import com.seatsync.common.error.ConflictException;
import com.seatsync.common.error.NotFoundException;
import com.seatsync.reservation.domain.Reservation;
import com.seatsync.reservation.domain.ReservationStatus;
import com.seatsync.reservation.dto.ReservationCreateRequest;
import com.seatsync.reservation.dto.ReservationResponse;
import com.seatsync.reservation.repository.ReservationQueryRepository;
import com.seatsync.reservation.repository.ReservationRepository;
import com.seatsync.space.domain.Space;
import com.seatsync.space.repository.SpaceRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final ReservationQueryRepository reservationQueryRepository;
    private final SpaceRepository spaceRepository;

    public ReservationService(
            ReservationRepository reservationRepository,
            ReservationQueryRepository reservationQueryRepository,
            SpaceRepository spaceRepository
    ) {
        this.reservationRepository = reservationRepository;
        this.reservationQueryRepository = reservationQueryRepository;
        this.spaceRepository = spaceRepository;
    }

    @Transactional
    public ReservationResponse create(ReservationCreateRequest request) {
        validatePeriod(request.startAt(), request.endAt());

        Space space = spaceRepository.findByIdWithOptimisticLock(request.spaceId())
                .orElseThrow(() -> new NotFoundException("공간을 찾을 수 없습니다."));

        boolean exists = reservationRepository.existsBySpace_IdAndStatusAndStartAtLessThanAndEndAtGreaterThan(
                space.getId(),
                ReservationStatus.CONFIRMED,
                request.endAt(),
                request.startAt()
        );

        if (exists) {
            throw new ConflictException("이미 예약된 시간대입니다.");
        }

        Reservation reservation = reservationRepository.save(
                new Reservation(space, request.startAt(), request.endAt(), request.reserverName())
        );
        return ReservationResponse.from(reservation);
    }

    @Transactional
    public void cancel(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("예약을 찾을 수 없습니다."));
        reservation.cancel();
    }

    @Transactional(readOnly = true)
    public List<ReservationResponse> findBySpaceAndPeriod(Long spaceId, LocalDateTime from, LocalDateTime to) {
        validatePeriod(from, to);
        return reservationQueryRepository.findConfirmedBySpaceAndPeriod(spaceId, from, to).stream()
                .map(ReservationResponse::from)
                .toList();
    }

    private void validatePeriod(LocalDateTime startAt, LocalDateTime endAt) {
        if (!startAt.isBefore(endAt)) {
            throw new BadRequestException("예약 종료 시간은 시작 시간보다 뒤여야 합니다.");
        }
    }
}
