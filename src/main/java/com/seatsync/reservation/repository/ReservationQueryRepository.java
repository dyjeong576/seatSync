package com.seatsync.reservation.repository;

import static com.seatsync.reservation.domain.QReservation.reservation;

import com.querydsl.jpa.impl.JPAQueryFactory;
import com.seatsync.reservation.domain.Reservation;
import com.seatsync.reservation.domain.ReservationStatus;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Repository;

@Repository
public class ReservationQueryRepository {

    private final JPAQueryFactory queryFactory;

    public ReservationQueryRepository(JPAQueryFactory queryFactory) {
        this.queryFactory = queryFactory;
    }

    public List<Reservation> findConfirmedBySpaceAndPeriod(Long spaceId, LocalDateTime from, LocalDateTime to) {
        return queryFactory
                .selectFrom(reservation)
                .join(reservation.space).fetchJoin()
                .where(
                        reservation.space.id.eq(spaceId),
                        reservation.status.eq(ReservationStatus.CONFIRMED),
                        reservation.startAt.lt(to),
                        reservation.endAt.gt(from)
                )
                .orderBy(reservation.startAt.asc())
                .fetch();
    }
}
