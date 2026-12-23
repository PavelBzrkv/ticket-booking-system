package com.example.booking_service.service;

import com.example.booking_service.dto.request.EventRequestDto;
import com.example.booking_service.dto.response.EventResponseDto;
import com.example.booking_service.entity.Event;
import com.example.booking_service.exception.ResourceNotFoundException;
import com.example.booking_service.mapper.EventMapper;
import com.example.booking_service.repository.EventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EventService {

    private final EventRepository eventRepository;
    private final EventMapper eventMapper;

    @CacheEvict(value = "events", allEntries = true)
    @Transactional
    public EventResponseDto createEvent(EventRequestDto requestDto) {
        Event event = eventMapper.toEntity(requestDto);
        Event savedEvent = eventRepository.save(event);
        return eventMapper.toResponseDto(savedEvent);
    }

    @Cacheable(value = "events")
    @Transactional(readOnly = true)
    public List<EventResponseDto> getAllEvents() {
        LocalDateTime now = LocalDateTime.now();
        List<Event> events = eventRepository.findAllByEventDateAfterOrderByEventDateAsc(now);
        return events.stream().map(eventMapper::toResponseDto)
                .collect(Collectors.toCollection(ArrayList::new));
    }

    @Cacheable(value = "event", key = "#id")
    @Transactional(readOnly = true)
    public EventResponseDto getEventById(Long id) {
        return eventMapper.toResponseDto(eventRepository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("Мероприятие с ID " + id + " не найдено")));
    }
}
