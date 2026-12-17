package com.example.booking_service.util;

import com.example.booking_service.entity.Event;
import com.example.booking_service.entity.Role;
import com.example.booking_service.entity.Seat;
import com.example.booking_service.entity.SeatStatus;
import com.example.booking_service.entity.User;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public final class TestDataFactory {

    private TestDataFactory() {
    }

    public static Event createDefaultEvent() {
        Event event = new Event();
        event.setTitle("Концерт Алсу");
        event.setLocation("дк Ленина");
        event.setEventDate(LocalDateTime.of(2027, 2, 17, 19, 30));
        event.setCreatedAt(LocalDateTime.now());
        return event;
    }

    public static Seat createSeat(Event event, SeatStatus status) {
        Seat seat = new Seat();
        seat.setEvent(event);
        seat.setRowNumber(7);
        seat.setSeatNumber(15);
        seat.setPrice(new BigDecimal("2500.00"));
        seat.setStatus(status);
        return seat;
    }

    public static User createUser(int index) {
        User user = new User();
        user.setUsername("Ivan " + index);
        user.setEmail("Ivan-" + index + "@test.com");
        user.setPassword("123456-" + index);
        user.setRole(Role.USER);
        user.setCreatedAt(LocalDateTime.now());
        return user;
    }
}
