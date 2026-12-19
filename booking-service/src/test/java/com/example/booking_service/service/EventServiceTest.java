package com.example.booking_service.service;

import com.example.booking_service.dto.request.EventRequestDto;
import com.example.booking_service.dto.response.EventResponseDto;
import com.example.booking_service.entity.Event;
import com.example.booking_service.exception.ResourceNotFoundException;
import com.example.booking_service.mapper.EventMapper;
import com.example.booking_service.repository.EventRepository;
import com.example.booking_service.util.TestDataFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("Тестирование EventService")
class EventServiceTest {

    @Mock
    private EventRepository eventRepository;

    @Mock
    private EventMapper eventMapper;

    @InjectMocks
    private EventService eventService;

    private EventRequestDto requestDto;
    private Event event;
    private EventResponseDto responseDto;

    @BeforeEach
    void setUp() {
        requestDto = new EventRequestDto();
        requestDto.setTitle("Концерт Алсу");
        requestDto.setEventDate(LocalDateTime.of(2027, 2, 17, 19, 30));

        event = TestDataFactory.createDefaultEvent();
        event.setId(1L);

        responseDto = new EventResponseDto();
        responseDto.setId(1L);
        responseDto.setTitle("Концерт Алсу");
        responseDto.setEventDate(LocalDateTime.of(2027, 2, 17, 19, 30));
    }

    @Nested
    @DisplayName("Создание события (createEvent)")
    class CreateEventTests {

        @Test
        @DisplayName("Успешное создание события")
        void shouldCreateEventSuccessfully() {
            when(eventMapper.toEntity(requestDto)).thenReturn(event);
            when(eventRepository.save(event)).thenReturn(event);
            when(eventMapper.toResponseDto(event)).thenReturn(responseDto);

            EventResponseDto actualResponseDto = eventService.createEvent(requestDto);

            assertNotNull(actualResponseDto);
            assertEquals(responseDto.getId(), actualResponseDto.getId());
            assertEquals(responseDto, actualResponseDto);

            verify(eventRepository).save(event);
        }
    }

    @Nested
    @DisplayName("Получение всех событий (getAllEvents)")
    class GetAllEventsTests {

        @Test
        @DisplayName("Успешное получение всех событий")
        void shouldGetAllEventsSuccessfully() {
            when(eventRepository.findAllByEventDateAfterOrderByEventDateAsc(
                    any(LocalDateTime.class))).thenReturn(List.of(event));
            when(eventMapper.toResponseDto(event)).thenReturn(responseDto);

            List<EventResponseDto> actualList = eventService.getAllEvents();

            assertNotNull(actualList);
            assertEquals(1, actualList.size());
            assertEquals(responseDto, actualList.getFirst());
        }
    }

    @Nested
    @DisplayName("Получение события по Id (getEventById)")
    class GetEventByIdTests {

        @Test
        @DisplayName("Успешное получение события по Id")
        void shouldGetEventByIdSuccessfully() {
            when(eventRepository.findById(event.getId())).thenReturn(Optional.of(event));
            when(eventMapper.toResponseDto(event)).thenReturn(responseDto);

            EventResponseDto actualResponseDto = eventService.getEventById(event.getId());

            assertNotNull(actualResponseDto);
            assertEquals(responseDto.getId(), actualResponseDto.getId());
        }

        @Test
        @DisplayName("Ошибка ResourceNotFoundException, если событие по Id не найдено")
        void shouldThrowResourceNotFoundExceptionWhenGetEventByIdNotFound() {
            when(eventRepository.findById(event.getId())).thenReturn(Optional.empty());

            assertThrows(ResourceNotFoundException.class,
                    () -> eventService.getEventById(event.getId()));
            
            verify(eventMapper, never()).toResponseDto(any());
        }
    }
}
