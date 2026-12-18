package com.example.booking_service.service;

import com.example.booking_service.dto.request.SeatRequestDto;
import com.example.booking_service.dto.response.SeatResponseDto;
import com.example.booking_service.entity.Event;
import com.example.booking_service.entity.Seat;
import com.example.booking_service.entity.SeatStatus;
import com.example.booking_service.exception.ResourceNotFoundException;
import com.example.booking_service.exception.SeatAlreadyExistsException;
import com.example.booking_service.mapper.SeatMapper;
import com.example.booking_service.repository.EventRepository;
import com.example.booking_service.repository.SeatRepository;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("Тестирование SeatService")
class SeatServiceTest {

    @Mock
    private EventRepository eventRepository;

    @Mock
    private SeatRepository seatRepository;

    @Mock
    private SeatMapper seatMapper;

    @InjectMocks
    private SeatService seatService;

    private Event event;
    private Seat seat;
    private SeatRequestDto requestDto;
    private SeatResponseDto responseDto;

    @BeforeEach
    void setUp() {
        event = TestDataFactory.createDefaultEvent();
        event.setId(1L);

        requestDto = new SeatRequestDto();
        requestDto.setRowNumber(7);
        requestDto.setSeatNumber(15);

        seat = TestDataFactory.createSeat(event, SeatStatus.AVAILABLE);
        seat.setId(1L);

        responseDto = new SeatResponseDto();
        responseDto.setId(1L);
    }

    @Nested
    @DisplayName("Создание места (createSeat)")
    class CreateSeaTests {

        @Test
        @DisplayName("Успешное создание места")
        void shouldCreateSeatSuccessfully() {
            when(eventRepository.findById(event.getId())).thenReturn(Optional.of(event));
            when(seatRepository.existsByEventIdAndRowNumberAndSeatNumber(event.getId(),
                    requestDto.getRowNumber(), requestDto.getSeatNumber())).thenReturn(false);
            when(seatMapper.toEntity(requestDto)).thenReturn(seat);
            when(seatRepository.save(seat)).thenReturn(seat);
            when(seatMapper.toResponseDto(seat)).thenReturn(responseDto);

            SeatResponseDto actualResponseDto = seatService.createSeat(event.getId(), requestDto);

            assertNotNull(actualResponseDto);
            assertEquals(responseDto, actualResponseDto);

            ArgumentCaptor<Seat> captor = ArgumentCaptor.forClass(Seat.class);
            verify(seatRepository).save(captor.capture());
            Seat capturedSeat = captor.getValue();

            assertNotNull(capturedSeat);
            assertEquals(event, capturedSeat.getEvent());
        }

        @Test
        @DisplayName("Ошибка ResourceNotFoundException, если событие не найдено")
        void shouldThrowResourceNotFoundExceptionWhenEventNotFound() {
            when(eventRepository.findById(event.getId())).thenReturn(Optional.empty());

            assertThrows(ResourceNotFoundException.class,
                    () -> seatService.createSeat(event.getId(), requestDto));

            verify(seatRepository, never()).existsByEventIdAndRowNumberAndSeatNumber(
                    any(), any(), any());
            verify(seatRepository, never()).save(any());
            verify(seatMapper, never()).toEntity(any());
        }

        @Test
        @DisplayName("Ошибка SeatAlreadyExistsException, если указанное место занято")
        void shouldThrowSeatAlreadyExistsException() {
            when(eventRepository.findById(event.getId())).thenReturn(Optional.of(event));
            when(seatRepository.existsByEventIdAndRowNumberAndSeatNumber(event.getId(),
                    requestDto.getRowNumber(), requestDto.getSeatNumber())).thenReturn(true);

            assertThrows(SeatAlreadyExistsException.class,
                    () -> seatService.createSeat(event.getId(), requestDto));

            verify(seatRepository, never()).save(any());
            verify(seatMapper, never()).toEntity(any());
        }
    }

    @Nested
    @DisplayName("Получение мест по ID события (getSeatsByEventId)")
    class GetSeatsByEventIdTests {

        @Test
        @DisplayName("Успешное получение списка мест")
        void shouldGetSeatsByEventIdSuccessfully() {
            when(eventRepository.existsById(event.getId())).thenReturn(true);
            when(seatRepository.findAllByEventIdOrderByRowNumberAscSeatNumberAsc(event.getId()))
                    .thenReturn(List.of(seat));
            when(seatMapper.toResponseDto(seat)).thenReturn(responseDto);

            List<SeatResponseDto> actualList = seatService.getSeatsByEventId(event.getId());

            assertNotNull(actualList);
            assertEquals(1, actualList.size());
            assertEquals(responseDto, actualList.getFirst());
        }

        @Test
        @DisplayName("Ошибка ResourceNotFoundException, если указанное событие не найдено")
        void shouldThrowResourceNotFoundExceptionWhenGetSeatsByEventIdNotFound() {
            when(eventRepository.existsById(event.getId())).thenReturn(false);

            assertThrows(ResourceNotFoundException.class,
                    () -> seatService.getSeatsByEventId(event.getId()));

            verify(seatRepository, never()).findAllByEventIdOrderByRowNumberAscSeatNumberAsc(any());
            verify(seatMapper, never()).toResponseDto(any());
        }
    }
}
