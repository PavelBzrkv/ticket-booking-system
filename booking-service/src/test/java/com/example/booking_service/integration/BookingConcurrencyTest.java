package com.example.booking_service.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.example.booking_service.entity.*;
import com.example.booking_service.exception.SeatAlreadyBookingException;
import com.example.booking_service.repository.BookingRepository;
import com.example.booking_service.repository.EventRepository;
import com.example.booking_service.repository.SeatRepository;
import com.example.booking_service.repository.UserRepository;
import com.example.booking_service.service.BookingService;
import com.example.booking_service.util.TestDataFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.OptimisticLockingFailureException;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

@SpringBootTest
public class BookingConcurrencyTest {

    @Autowired
    UserRepository userRepository;

    @Autowired
    EventRepository eventRepository;

    @Autowired
    SeatRepository seatRepository;

    @Autowired
    BookingService bookingService;

    @Autowired
    BookingRepository bookingRepository;

    private Long testSeatId;
    private final List<String> userEmails = new ArrayList<>();

    @BeforeEach
    void setUp() {

        Event savedEvent = eventRepository.save(TestDataFactory.createDefaultEvent());

        Seat savedSeat = seatRepository.save(TestDataFactory.createSeat(savedEvent, SeatStatus.AVAILABLE));
        testSeatId = savedSeat.getId();

        for (int i = 0; i < 10; i++) {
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
    void shouldBookSeatOnlyOnceConcurrently() throws InterruptedException {
        ExecutorService executorService = Executors.newFixedThreadPool(10);

        CountDownLatch startLatch = new CountDownLatch(1);

        CountDownLatch doneLatch = new CountDownLatch(10);

        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger conflictCount = new AtomicInteger(0);

        for (int i = 0; i < 10; i++) {
            String email = userEmails.get(i);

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
        doneLatch.await();
        executorService.shutdown();

        assertEquals(1, successCount.get());
        assertEquals(9, conflictCount.get());
        assertEquals(1, bookingRepository.count());
    }
}
