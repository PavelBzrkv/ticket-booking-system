package com.example.booking_service.integration;

import com.example.booking_service.entity.Event;
import com.example.booking_service.entity.Seat;
import com.example.booking_service.entity.SeatStatus;
import com.example.booking_service.entity.User;
import com.example.booking_service.exception.SeatAlreadyBookingException;
import com.example.booking_service.repository.BookingRepository;
import com.example.booking_service.repository.EventRepository;
import com.example.booking_service.repository.SeatRepository;
import com.example.booking_service.repository.UserRepository;
import com.example.booking_service.service.BookingService;
import com.example.booking_service.util.TestDataFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.OptimisticLockingFailureException;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@DisplayName("Тестирование конкурентного бронирования (BookingConcurrencyTest)")
class BookingConcurrencyTest {

    private static final int THREAD_COUNT = 10;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private SeatRepository seatRepository;

    @Autowired
    private BookingService bookingService;

    @Autowired
    private BookingRepository bookingRepository;

    private final List<String> userEmails = new ArrayList<>();
    private Long testSeatId;

    @BeforeEach
    void setUp() {
        Event savedEvent = eventRepository.save(TestDataFactory.createDefaultEvent());
        Seat savedSeat = seatRepository.save(TestDataFactory.createSeat(savedEvent, SeatStatus.AVAILABLE));
        testSeatId = savedSeat.getId();

        for (int i = 0; i < THREAD_COUNT; i++) {
            User savedUser = userRepository.save(TestDataFactory.createUser(i));
            userEmails.add(savedUser.getEmail());
        }
    }

    @AfterEach
    void tearDown() {
        bookingRepository.deleteAll();
        seatRepository.deleteAll();
        eventRepository.deleteAll();
        userRepository.deleteAll();
        userEmails.clear();
    }

    @Test
    @DisplayName("При одновременном бронировании одного места 10 пользователями успешной должна быть только 1 бронь")
    void shouldBookSeatOnlyOnceConcurrently() throws InterruptedException {
        ExecutorService executorService = Executors.newFixedThreadPool(THREAD_COUNT);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(THREAD_COUNT);

        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger conflictCount = new AtomicInteger(0);

        try {
            for (String email : userEmails) {
                executorService.submit(() -> {
                    try {
                        startLatch.await();
                        bookingService.createBooking(testSeatId, email);
                        successCount.incrementAndGet();
                    } catch (OptimisticLockingFailureException | SeatAlreadyBookingException e) {
                        conflictCount.incrementAndGet();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    } finally {
                        doneLatch.countDown();
                    }
                });
            }

            startLatch.countDown();
            boolean completedInTime = doneLatch.await(10, TimeUnit.SECONDS);
            assertTrue(completedInTime, "Потоки не успели завершить работу за отведенное время");
        } finally {
            executorService.shutdown();
        }

        assertEquals(1, successCount.get());
        assertEquals(THREAD_COUNT - 1, conflictCount.get());
        assertEquals(1, bookingRepository.count());
    }
}
