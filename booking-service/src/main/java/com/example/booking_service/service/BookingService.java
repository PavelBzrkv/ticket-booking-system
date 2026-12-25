package com.example.booking_service.service;

import com.example.booking_service.dto.response.BookingResponseDto;
import com.example.booking_service.entity.Booking;
import com.example.booking_service.entity.BookingStatus;
import com.example.booking_service.entity.Seat;
import com.example.booking_service.entity.SeatStatus;
import com.example.booking_service.entity.User;
import com.example.booking_service.exception.BookingAccessDeniedException;
import com.example.booking_service.exception.ResourceNotFoundException;
import com.example.booking_service.exception.SeatAlreadyBookingException;
import com.example.booking_service.mapper.BookingMapper;
import com.example.booking_service.repository.BookingRepository;
import com.example.booking_service.repository.SeatRepository;
import com.example.booking_service.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BookingService {

    private final StringRedisTemplate stringRedisTemplate;

    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final SeatRepository seatRepository;
    private final BookingMapper bookingMapper;

    @Transactional
    public BookingResponseDto createBooking(Long seatId, String userEmail) {
        User user = userRepository.findUserByEmail(userEmail).orElseThrow(
                () -> new ResourceNotFoundException("Пользователь не найден"));

        Seat seat = seatRepository.findById(seatId).orElseThrow(
                () -> new ResourceNotFoundException("Место не найдено"));

        if (seat.getStatus() != SeatStatus.AVAILABLE) {
            throw new SeatAlreadyBookingException("Место уже занято");
        }

        seat.setStatus(SeatStatus.RESERVED);
        Seat savedSeat = seatRepository.save(seat);

        Booking booking = new Booking();
        booking.setUser(user);
        booking.setSeat(savedSeat);
        booking.setStatus(BookingStatus.PENDING);
        booking.setExpiresAt(LocalDateTime.now().plusMinutes(10));
        Booking savedBooking = bookingRepository.save(booking);

        stringRedisTemplate.opsForValue().set(
                "booking:expiration:" + savedBooking.getId(),
                "pending",
                Duration.ofMinutes(10)
        );

        return bookingMapper.toResponseDto(savedBooking);
    }

    @Transactional
    public void cancelExpiredBooking(Long bookingId) {
        bookingRepository.findById(bookingId).ifPresent(booking -> {
            if (booking.getStatus() == BookingStatus.PENDING) {
                booking.setStatus(BookingStatus.CANCELLED);
                Seat seat = booking.getSeat();
                seat.setStatus(SeatStatus.AVAILABLE);
                seatRepository.save(seat);
                bookingRepository.save(booking);
            }
        });
    }

    @Transactional(readOnly = true)
    public List<BookingResponseDto> getUserBookings(String userEmail) {
        User user = userRepository.findUserByEmail(userEmail).orElseThrow(
                () -> new ResourceNotFoundException("Пользователь не найден"));

        return bookingRepository.findAllByUserId(user.getId()).stream()
                .map(bookingMapper::toResponseDto)
                .toList();
    }

    @Transactional
    public BookingResponseDto payBooking(Long bookingId, String userEmail) {
        Booking currentBooking = bookingRepository.findById(bookingId).orElseThrow(
                () -> new ResourceNotFoundException("Бронирование не найдено"));

        User currentUser = userRepository.findUserByEmail(userEmail).orElseThrow(
                () -> new ResourceNotFoundException("Пользователь не найден"));

        if (!currentBooking.getUser().getId().equals(currentUser.getId())) {
            throw new BookingAccessDeniedException("Вы не можете оплатить чужое бронирование");
        }

        if (currentBooking.getStatus() != BookingStatus.PENDING) {
            throw new SeatAlreadyBookingException("Оплатить можно только бронирование в статусе PENDING");
        }

        currentBooking.setStatus(BookingStatus.PAID);
        Seat seat = currentBooking.getSeat();
        seat.setStatus(SeatStatus.SOLD);
        seatRepository.save(seat);

        Booking savedBooking = bookingRepository.save(currentBooking);

        stringRedisTemplate.delete("booking:expiration:" + currentBooking.getId());

        return bookingMapper.toResponseDto(savedBooking);
    }
}
