package com.example.booking_service.controller;

import com.example.booking_service.dto.request.BookingRequestDto;
import com.example.booking_service.dto.response.BookingResponseDto;
import com.example.booking_service.service.BookingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping(value = "/api/bookings")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BookingResponseDto createBooking(@Valid @RequestBody BookingRequestDto requestDto,
                                            Authentication authentication) {
        return bookingService.createBooking(requestDto.getSeatId(), authentication.getName());
    }

    @GetMapping("/my")
    public List<BookingResponseDto> getUserBookings(Authentication authentication) {
        return bookingService.getUserBookings(authentication.getName());
    }

    @PostMapping(value = "/{id}/pay")
    public BookingResponseDto createPaidBooking(@PathVariable Long id, Authentication authentication) {
        return bookingService.payBooking(id, authentication.getName());
    }
}
