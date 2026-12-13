package com.example.booking_service.controller;

import com.example.booking_service.dto.request.SeatRequestDto;
import com.example.booking_service.dto.response.SeatResponseDto;
import com.example.booking_service.service.SeatService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(value = "/api/events/{eventId}/seats", produces = "application/json;charset=UTF-8")
@RequiredArgsConstructor
public class SeatController {

    private final SeatService seatService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SeatResponseDto createSeat(@PathVariable Long eventId, @Valid @RequestBody SeatRequestDto requestDto) {
        return seatService.createSeat(eventId, requestDto);
    }

    @GetMapping
    public List<SeatResponseDto> getSeatsByEventId(@PathVariable Long eventId){
        return seatService.getSeatsByEventId(eventId);
    }
}
