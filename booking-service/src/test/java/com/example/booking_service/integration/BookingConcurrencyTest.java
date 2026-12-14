package com.example.booking_service.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import com.example.booking_service.entity.*;
import com.example.booking_service.exception.SeatAlreadyBookingException;
import com.example.booking_service.repository.BookingRepository;
import com.example.booking_service.repository.EventRepository;
import com.example.booking_service.repository.SeatRepository;
import com.example.booking_service.repository.UserRepository;
import com.example.booking_service.service.BookingService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.OptimisticLockingFailureException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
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
        Event event = new Event();
        event.setTitle("Концерт Алсу");
        event.setLocation("дк Ленина");
        event.setEventDate(LocalDateTime.of(2027, 02, 17, 19, 30));
        event.setCreatedAt(LocalDateTime.now());
        Event savedEvent = eventRepository.save(event);

        Seat seat = new Seat();
        seat.setEvent(savedEvent);
        seat.setRowNumber(7);
        seat.setSeatNumber(15);
        seat.setPrice(new BigDecimal("2500.00"));
        seat.setStatus(SeatStatus.AVAILABLE);
        Seat savedSeat = seatRepository.save(seat);
        testSeatId = savedSeat.getId();

        for (int i = 0; i < 10; i++) {
            User user = new User();
            user.setUsername("Ivan " + i);
            user.setEmail("Ivan-" + i + "@test.com");
            user.setPassword("123456-" + i);
            user.setRole(Role.USER);
            user.setCreatedAt(LocalDateTime.now());
            User savedUser = userRepository.save(user);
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
        assertEquals(9,conflictCount.get());
        assertEquals(1, bookingRepository.count());
    }
}
