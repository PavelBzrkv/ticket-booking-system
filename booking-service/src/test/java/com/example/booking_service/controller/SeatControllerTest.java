package com.example.booking_service.controller;

import com.example.booking_service.dto.request.SeatRequestDto;
import com.example.booking_service.dto.response.SeatResponseDto;
import com.example.booking_service.exception.ResourceNotFoundException;
import com.example.booking_service.security.CustomUserDetailsService;
import com.example.booking_service.security.JwtService;
import com.example.booking_service.security.SecurityConfig;
import com.example.booking_service.service.SeatService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(SeatController.class)
@Import(SecurityConfig.class)
class SeatControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private SeatService seatService;

    @MockitoBean
    JwtService jwtService;

    @MockitoBean
    CustomUserDetailsService customUserDetailsService;

    private SeatRequestDto seatRequestDto;
    private SeatResponseDto seatResponseDto;

    @BeforeEach
    void setUp() {
        seatRequestDto = new SeatRequestDto();
        seatRequestDto.setRowNumber(7);
        seatRequestDto.setSeatNumber(15);
        seatRequestDto.setPrice(new BigDecimal("2500"));

        seatResponseDto = new SeatResponseDto();
        seatResponseDto.setId(1L);
        seatResponseDto.setRowNumber(7);
        seatResponseDto.setSeatNumber(15);
    }

    @Nested
    @DisplayName("Создание места (createSeat)")
    class CreateSeatTests {

        @Test
        @DisplayName("Успешное создание места")
        @WithMockUser(roles = "ADMIN")
        void shouldCreateSeatSuccessfully() throws Exception {
            when(seatService.createSeat(eq(1L), any(SeatRequestDto.class)))
                    .thenReturn(seatResponseDto);

            String jsonString = objectMapper.writeValueAsString(seatRequestDto);

            mockMvc.perform(post("/api/events/{eventId}/seats", 1L)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonString))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.id").value(seatResponseDto.getId()))
                    .andExpect(jsonPath("$.rowNumber").value(seatResponseDto.getRowNumber()))
                    .andExpect(jsonPath("$.seatNumber").value(seatResponseDto.getSeatNumber()))
                    .andExpect(jsonPath("$.price").value(seatResponseDto.getPrice()));
        }

        @Test
        @DisplayName("Запрет доступа обычному пользователю")
        @WithMockUser(roles = "USER")
        void shouldCreateSeatForbidden() throws Exception {
            String jsonString = objectMapper.writeValueAsString(seatRequestDto);

            mockMvc.perform(post("/api/events/{eventId}/seats", 1L)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonString))
                    .andExpect(status().isForbidden());

            verifyNoInteractions(seatService);
        }

        @Test
        @DisplayName("Запрос без авторизации ")
        void shouldCreateSeatForbiddenWithoutAuthorization() throws Exception {
            String jsonString = objectMapper.writeValueAsString(seatRequestDto);

            mockMvc.perform(post("/api/events/{eventId}/seats", 1L)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonString))
                    .andExpect(status().isForbidden());

            verifyNoInteractions(seatService);
        }

        @Test
        @DisplayName("Ошибка валидации DTO")
        @WithMockUser(roles = "ADMIN")
        void shouldReturnBadRequestWhenDtoIsInvalid() throws Exception {
            seatRequestDto.setSeatNumber(0);
            seatRequestDto.setPrice(new BigDecimal("-500"));

            String jsonString = objectMapper.writeValueAsString(seatRequestDto);

            mockMvc.perform(post("/api/events/{eventId}/seats", 1L)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonString))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(seatService);
        }
    }

    @Nested
    @DisplayName("Получение мест по событию (getSeatsByEventId)")
    class GetSeatsByEventIdTests {

        @Test
        @DisplayName("Успешное получение списка мест")
        void shouldGetSeatsByEventIdSuccessfully() throws Exception {
            when(seatService.getSeatsByEventId(1L)).thenReturn(List.of(seatResponseDto));


            mockMvc.perform(get("/api/events/{eventId}/seats", 1L))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$[0].id").value(seatResponseDto.getId()))
                    .andExpect(jsonPath("$[0].rowNumber").value(seatResponseDto.getRowNumber()))
                    .andExpect(jsonPath("$[0].seatNumber").value(seatResponseDto.getSeatNumber()))
                    .andExpect(jsonPath("$[0].price").value(seatResponseDto.getPrice()));
        }

        @Test
        @DisplayName("Событие не найдено")
        void shouldGetSeatsByEventIdNotFound() throws Exception {
            when(seatService.getSeatsByEventId(99L))
                    .thenThrow(new ResourceNotFoundException("Мероприятие не найдено"));

            mockMvc.perform(get("/api/events/{eventId}/seats", 99L))
                    .andExpect(status().isNotFound());
        }
    }
}
