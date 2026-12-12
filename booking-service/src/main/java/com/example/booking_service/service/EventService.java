package com.example.booking_service.service;

import com.example.booking_service.dto.request.EventRequestDto;
import com.example.booking_service.dto.response.EventResponseDto;
import com.example.booking_service.entity.Event;
import com.example.booking_service.exception.ResourceNotFoundException;
import com.example.booking_service.mapper.EventMapper;
import com.example.booking_service.repository.EventRepository;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;


@Service
@RequiredArgsConstructor
public class EventService {

    private final EventRepository eventRepository;
    private final EventMapper eventMapper;

    @Transactional
    public EventResponseDto createEvent(EventRequestDto requestDto) {
        Event event = eventMapper.toEntity(requestDto);
        Event savedEvent = eventRepository.save(event);
        return eventMapper.toResponseDto(savedEvent);
    }

    @Transactional(readOnly = true)
    public List<EventResponseDto> getAllEvents() {
        LocalDateTime now = LocalDateTime.now();
        List<Event> events = eventRepository.findAllByEventDateAfterOrderByEventDateAsc(now);
        return events.stream().map(eventMapper::toResponseDto).toList();
    }

    @Transactional(readOnly = true)
    public EventResponseDto getEventById(Long id) {
        return eventMapper.toResponseDto(eventRepository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("Мероприятие с ID " + id + " не найдено")));
    }
}
