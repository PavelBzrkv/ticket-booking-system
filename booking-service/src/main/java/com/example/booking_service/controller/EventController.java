package com.example.booking_service.controller;

import com.example.booking_service.dto.request.EventRequestDto;
import com.example.booking_service.dto.response.EventResponseDto;
import com.example.booking_service.service.EventService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(value = "/api/events",produces = "application/json;charset=UTF-8")
@RequiredArgsConstructor
public class EventController {

    private final EventService eventService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EventResponseDto createNewEvent(@Valid @RequestBody EventRequestDto requestDto){
        return eventService.createEvent(requestDto);
    }

    @GetMapping
    public List<EventResponseDto> getEvents(){
        return eventService.getAllEvents();
    }

    @GetMapping("/{id}")
    public EventResponseDto getEventById(@PathVariable Long id){
        return eventService.getEventById(id);
    }

}
