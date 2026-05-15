package com.seatsync.reservation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.seatsync.common.error.ConflictException;
import com.seatsync.reservation.dto.ReservationCreateRequest;
import com.seatsync.reservation.repository.ReservationRepository;
import com.seatsync.reservation.service.ReservationService;
import com.seatsync.space.domain.Space;
import com.seatsync.space.repository.SpaceRepository;
import jakarta.persistence.OptimisticLockException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class ReservationServiceTest {

    @Autowired
    ReservationService reservationService;

    @Autowired
    ReservationRepository reservationRepository;

    @Autowired
    SpaceRepository spaceRepository;

    Long spaceId;

    @BeforeEach
    void setUp() {
        Space space = spaceRepository.save(new Space("회의실 A", "서울 강남구", 8));
        spaceId = space.getId();
    }

    @AfterEach
    void tearDown() {
        reservationRepository.deleteAll();
        spaceRepository.deleteAll();
    }

    @Test
    void 같은_공간에서_겹치지_않는_시간대는_예약할_수_있다() {
        LocalDateTime base = LocalDateTime.now().plusDays(1);

        reservationService.create(request(base.withHour(9), base.withHour(10), "예약자1"));
        reservationService.create(request(base.withHour(10), base.withHour(11), "예약자2"));

        assertThat(reservationRepository.count()).isEqualTo(2);
    }

    @Test
    void 같은_공간에서_겹치는_시간대는_예약할_수_없다() {
        LocalDateTime base = LocalDateTime.now().plusDays(1);

        reservationService.create(request(base.withHour(9), base.withHour(11), "예약자1"));

        assertThatThrownBy(() -> reservationService.create(request(base.withHour(10), base.withHour(12), "예약자2")))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void 취소된_예약은_중복_판단에서_제외된다() {
        LocalDateTime base = LocalDateTime.now().plusDays(1);

        Long reservationId = reservationService.create(request(base.withHour(9), base.withHour(10), "예약자1")).id();
        reservationService.cancel(reservationId);
        reservationService.create(request(base.withHour(9), base.withHour(10), "예약자2"));

        assertThat(reservationRepository.count()).isEqualTo(2);
    }

    @Test
    void 동시에_같은_시간대를_예약하면_하나만_성공한다() throws InterruptedException {
        int threadCount = 8;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch ready = new CountDownLatch(threadCount);
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(threadCount);
        AtomicInteger successCount = new AtomicInteger();
        AtomicInteger rejectedCount = new AtomicInteger();
        List<Throwable> unexpected = Collections.synchronizedList(new ArrayList<>());
        LocalDateTime base = LocalDateTime.now().plusDays(1).withHour(13);

        for (int i = 0; i < threadCount; i++) {
            int index = i;
            executor.submit(() -> {
                ready.countDown();
                try {
                    start.await();
                    reservationService.create(request(base, base.plusHours(1), "예약자" + index));
                    successCount.incrementAndGet();
                } catch (ConflictException | OptimisticLockException | OptimisticLockingFailureException exception) {
                    rejectedCount.incrementAndGet();
                } catch (Throwable throwable) {
                    unexpected.add(throwable);
                } finally {
                    done.countDown();
                }
            });
        }

        ready.await(3, TimeUnit.SECONDS);
        start.countDown();
        done.await(10, TimeUnit.SECONDS);
        executor.shutdown();

        assertThat(unexpected).isEmpty();
        assertThat(successCount.get()).isEqualTo(1);
        assertThat(rejectedCount.get()).isEqualTo(threadCount - 1);
        assertThat(reservationRepository.count()).isEqualTo(1);
    }

    private ReservationCreateRequest request(LocalDateTime startAt, LocalDateTime endAt, String reserverName) {
        return new ReservationCreateRequest(spaceId, startAt, endAt, reserverName);
    }
}
