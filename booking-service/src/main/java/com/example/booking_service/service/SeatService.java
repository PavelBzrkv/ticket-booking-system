package com.example.booking_service.service;

import com.example.booking_service.dto.request.SeatRequestDto;
import com.example.booking_service.dto.response.SeatResponseDto;
import com.example.booking_service.entity.Event;
import com.example.booking_service.entity.Seat;
import com.example.booking_service.exception.ResourceNotFoundException;
import com.example.booking_service.exception.SeatAlreadyExistsException;
import com.example.booking_service.exception.UserAlreadyExistsException;
import com.example.booking_service.mapper.SeatMapper;
import com.example.booking_service.repository.EventRepository;
import com.example.booking_service.repository.SeatRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SeatService {

    private final SeatRepository seatRepository;
    private final EventRepository eventRepository;
    private final SeatMapper seatMapper;

    @Transactional
    public SeatResponseDto createSeat(Long eventId, SeatRequestDto requestDto) {
        Event event = eventRepository.findById(eventId).orElseThrow(
                () -> new ResourceNotFoundException("Мероприятие не найдено"));

        if (seatRepository.existsByEventIdAndRowNumberAndSeatNumber(eventId, requestDto.getRowNumber(),
                requestDto.getSeatNumber()) == true) {
            throw new SeatAlreadyExistsException("Место занято");
        }
        Seat seat = seatMapper.toEntity(requestDto);
        seat.setEvent(event);
        Seat savedSeat = seatRepository.save(seat);
        return seatMapper.toResponseDto(savedSeat);
    }

    @Transactional(readOnly = true)
    public List<SeatResponseDto> getSeatsByEventId(Long eventId) {
        if (!eventRepository.existsById(eventId)){
            throw new ResourceNotFoundException("Мероприятие не найдено");
        }

        List<Seat> seats = seatRepository.findAllByEventIdOrderByRowNumberAscSeatNumberAsc(eventId);
        return seats.stream().map(seatMapper::toResponseDto).toList();
    }
}
