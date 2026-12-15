package com.example.booking_service.service;

import com.example.booking_service.dto.response.BookingResponseDto;
import com.example.booking_service.entity.*;
import com.example.booking_service.mapper.BookingMapper;
import com.example.booking_service.repository.BookingRepository;
import com.example.booking_service.repository.SeatRepository;
import com.example.booking_service.repository.UserRepository;
import com.example.booking_service.util.TestDataFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;

import java.util.Optional;

@ExtendWith(MockitoExtension.class)
public class BookingServiceTest {
    @Mock
    private BookingRepository bookingRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private SeatRepository seatRepository;
    @Mock
    private BookingMapper bookingMapper;
    @InjectMocks
    private BookingService bookingService;

    private Event event;
    private Seat seat;
    private User user;

    @BeforeEach
    void setUp() {
        event = TestDataFactory.createDefaultEvent();

        seat = TestDataFactory.createSeat(event, SeatStatus.AVAILABLE);
        seat.setId(1L);

        user = TestDataFactory.createUser(1);
    }

    @Test
    void  shouldCreateBookingSuccessfully() {
        Booking savedBooking = new Booking();
        savedBooking.setSeat(seat);
        savedBooking.setUser(user);
        BookingResponseDto expectedResponse = new BookingResponseDto();
        expectedResponse.setId(1L);
        expectedResponse.setStatus(BookingStatus.PENDING);

        when(userRepository.findUserByEmail(user.getEmail())).thenReturn(Optional.of(user));
        when(seatRepository.findById(seat.getId())).thenReturn(Optional.of(seat));
        when(seatRepository.save(any(Seat.class))).thenReturn(seat);
        when(bookingRepository.save(any(Booking.class))).thenReturn(savedBooking);
        when(bookingMapper.toResponseDto(savedBooking)).thenReturn(expectedResponse);

        BookingResponseDto actualResponse = bookingService.createBooking(seat.getId(), user.getEmail());

        assertNotNull(actualResponse);
        assertEquals(expectedResponse, actualResponse);
        assertEquals(SeatStatus.RESERVED, seat.getStatus());

        verify(seatRepository).save(seat);
        verify(bookingRepository).save(any(Booking.class));
    }
}
