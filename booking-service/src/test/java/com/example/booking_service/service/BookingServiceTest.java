package com.example.booking_service.service;

import com.example.booking_service.dto.response.BookingResponseDto;
import com.example.booking_service.entity.Booking;
import com.example.booking_service.entity.BookingStatus;
import com.example.booking_service.entity.Event;
import com.example.booking_service.entity.Seat;
import com.example.booking_service.entity.SeatStatus;
import com.example.booking_service.entity.User;
import com.example.booking_service.exception.ResourceNotFoundException;
import com.example.booking_service.exception.SeatAlreadyBookingException;
import com.example.booking_service.mapper.BookingMapper;
import com.example.booking_service.repository.BookingRepository;
import com.example.booking_service.repository.SeatRepository;
import com.example.booking_service.repository.UserRepository;
import com.example.booking_service.util.TestDataFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("Тестирование BookingService")
class BookingServiceTest {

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

    private Seat seat;
    private User user;
    private Booking booking;
    private BookingResponseDto expectedResponse;

    @BeforeEach
    void setUp() {
        Event event = TestDataFactory.createDefaultEvent();
        seat = TestDataFactory.createSeat(event, SeatStatus.AVAILABLE);
        seat.setId(1L);

        user = TestDataFactory.createUser(1);
        user.setId(1L);

        booking = new Booking();
        booking.setSeat(seat);
        booking.setUser(user);

        expectedResponse = new BookingResponseDto();
        expectedResponse.setId(1L);
        expectedResponse.setStatus(BookingStatus.PENDING);
    }

    @Nested
    @DisplayName("Создание бронирования (createBooking)")
    class CreateBookingTests {

        @Test
        @DisplayName("Успешное создание бронирования")
        void shouldCreateBookingSuccessfully() {
            when(userRepository.findUserByEmail(user.getEmail())).thenReturn(Optional.of(user));
            when(seatRepository.findById(seat.getId())).thenReturn(Optional.of(seat));
            when(seatRepository.save(any(Seat.class))).thenReturn(seat);
            when(bookingRepository.save(any(Booking.class))).thenReturn(booking);
            when(bookingMapper.toResponseDto(booking)).thenReturn(expectedResponse);

            BookingResponseDto actualResponse = bookingService.createBooking(seat.getId(), user.getEmail());

            assertNotNull(actualResponse);
            assertEquals(expectedResponse, actualResponse);
            assertEquals(SeatStatus.RESERVED, seat.getStatus());

            verify(seatRepository).save(seat);
            ArgumentCaptor<Booking> captor = ArgumentCaptor.forClass(Booking.class);
            verify(bookingRepository).save(captor.capture());
            Booking capturedBooking = captor.getValue();

            assertNotNull(capturedBooking.getExpiresAt());
            assertEquals(user, capturedBooking.getUser());
            assertEquals(seat, capturedBooking.getSeat());
            assertEquals(BookingStatus.PENDING, capturedBooking.getStatus());
        }

        @Test
        @DisplayName("Ошибка ResourceNotFoundException, если указанное место не найдено")
        void shouldThrowResourceNotFoundExceptionWhenSeatNotFound() {
            when(userRepository.findUserByEmail(user.getEmail())).thenReturn(Optional.of(user));
            when(seatRepository.findById(seat.getId())).thenReturn(Optional.empty());

            assertThrows(ResourceNotFoundException.class,
                    () -> bookingService.createBooking(seat.getId(), user.getEmail()));

            verify(seatRepository, never()).save(any(Seat.class));
            verify(bookingRepository, never()).save(any(Booking.class));
        }

        @Test
        @DisplayName("Ошибка ResourceNotFoundException, если пользователь с таким email не найден")
        void shouldThrowResourceNotFoundExceptionWhenUserNotFound() {
            when(userRepository.findUserByEmail(user.getEmail())).thenReturn(Optional.empty());

            assertThrows(ResourceNotFoundException.class,
                    () -> bookingService.createBooking(seat.getId(), user.getEmail()));

            verify(seatRepository, never()).findById(any());
            verify(seatRepository, never()).save(any());
            verify(bookingRepository, never()).save(any());
        }

        @Test
        @DisplayName("Ошибка SeatAlreadyBookingException, если выбранное место уже забронировано")
        void shouldThrowSeatAlreadyBookingExceptionWhenSeatIsNotAvailable() {
            seat.setStatus(SeatStatus.RESERVED);

            when(userRepository.findUserByEmail(user.getEmail())).thenReturn(Optional.of(user));
            when(seatRepository.findById(seat.getId())).thenReturn(Optional.of(seat));

            assertThrows(SeatAlreadyBookingException.class,
                    () -> bookingService.createBooking(seat.getId(), user.getEmail()));
            assertEquals(SeatStatus.RESERVED, seat.getStatus());

            verify(seatRepository, never()).save(any());
            verify(bookingRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("Получение бронирований пользователя (getUserBookings)")
    class GetUserBookingsTests {

        @Test
        @DisplayName("Успешное получение списка бронирований пользователя")
        void shouldGetUserBookingsSuccessfully() {
            when(userRepository.findUserByEmail(user.getEmail())).thenReturn(Optional.of(user));
            when(bookingRepository.findAllByUserId(user.getId())).thenReturn(List.of(booking));
            when(bookingMapper.toResponseDto(booking)).thenReturn(expectedResponse);

            List<BookingResponseDto> actualList = bookingService.getUserBookings(user.getEmail());

            assertEquals(1, actualList.size());
            assertEquals(expectedResponse, actualList.getFirst());
        }

        @Test
        @DisplayName("Ошибка ResourceNotFoundException, если пользователь с таким email не найден")
        void shouldThrowResourceNotFoundExceptionWhenUserNotFoundOnGetBookings() {
            when(userRepository.findUserByEmail(user.getEmail())).thenReturn(Optional.empty());

            assertThrows(ResourceNotFoundException.class,
                    () -> bookingService.getUserBookings(user.getEmail()));

            verify(bookingRepository, never()).findAllByUserId(any());
            verify(bookingMapper, never()).toResponseDto(any());
        }
    }
}
