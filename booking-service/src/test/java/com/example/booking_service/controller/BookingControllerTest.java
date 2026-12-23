package com.example.booking_service.controller;


import com.example.booking_service.dto.request.BookingRequestDto;
import com.example.booking_service.dto.response.BookingResponseDto;
import com.example.booking_service.entity.BookingStatus;
import com.example.booking_service.security.CustomUserDetailsService;
import com.example.booking_service.security.JwtService;
import com.example.booking_service.security.SecurityConfig;
import com.example.booking_service.service.BookingService;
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
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(BookingController.class)
@Import(SecurityConfig.class)
class BookingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private BookingService bookingService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    private BookingRequestDto bookingRequestDto;
    private BookingResponseDto bookingResponseDto;

    @BeforeEach
    void setUp() {
        bookingRequestDto = new BookingRequestDto();
        bookingRequestDto.setSeatId(1L);

        bookingResponseDto = new BookingResponseDto();
        bookingResponseDto.setId(1l);
        bookingResponseDto.setSeatId(1L);
        bookingResponseDto.setEventTitle("Концерт Алсу");
        bookingResponseDto.setStatus(BookingStatus.PENDING);
        bookingResponseDto.setPrice(new BigDecimal(2500));
        bookingResponseDto.setCreatedAt(LocalDateTime.of(2026, 1, 1, 1, 1, 1));
    }

    @Nested
    @DisplayName("Создание бронирования (createBooking)")
    class CreateBooking {

        @Test
        @DisplayName("Успешное создание бронирования")
        @WithMockUser(username = "user@example.com")
        void shouldCreateBookingSuccessfully() throws Exception {
            when(bookingService.createBooking(1L, "user@example.com")).thenReturn(bookingResponseDto);

            String jsonString = objectMapper.writeValueAsString(bookingRequestDto);

            mockMvc.perform(post("/api/bookings")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonString))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.id").value(1L))
                    .andExpect(jsonPath("$.seatId").value(bookingResponseDto.getSeatId()))
                    .andExpect(jsonPath("$.eventTitle").value(bookingResponseDto.getEventTitle()))
                    .andExpect(jsonPath("$.status").value(bookingResponseDto.getStatus().toString()))
                    .andExpect(jsonPath("$.price").value(bookingResponseDto.getPrice().doubleValue()))
                    .andExpect(jsonPath("$.createdAt").value(bookingResponseDto.getCreatedAt().toString()));

            verify(bookingService).createBooking(1L, "user@example.com");
        }

        @Test
        @DisplayName("Ошибка валидации")
        @WithMockUser(username = "user@example.com")
        void shouldReturnBadRequestWhenRequestIsInvalid() throws Exception {
            bookingRequestDto.setSeatId(-1L);

            String jsonString = objectMapper.writeValueAsString(bookingRequestDto);

            mockMvc.perform(post("/api/bookings")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonString))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(bookingService);
        }

        @Test
        @DisplayName("Анонимный запрос")
        void shouldReturnForbiddenWhenUserIsAnonymous() throws Exception {
            String jsonString = objectMapper.writeValueAsString(bookingRequestDto);

            mockMvc.perform(post("/api/bookings")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonString))
                    .andExpect(status().isForbidden());

            verifyNoInteractions(bookingService);
        }
    }

    @Nested
    @DisplayName("Получение бронирований пользователя (getUserBookings)")
    class GetUserBookings {

        @Test
        @DisplayName("Успешное получение бронирований пользователя")
        @WithMockUser(username = "user@example.com")
        void shouldGetUserBookingsSuccessfully() throws Exception {
            when(bookingService.getUserBookings("user@example.com")).thenReturn(List.of(bookingResponseDto));

            mockMvc.perform(get("/api/bookings/my"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(1))
                    .andExpect(jsonPath("$[0].id").value(1L))
                    .andExpect(jsonPath("$[0].seatId").value(bookingResponseDto.getSeatId()))
                    .andExpect(jsonPath("$[0].eventTitle").value(bookingResponseDto.getEventTitle()))
                    .andExpect(jsonPath("$[0].status").value(bookingResponseDto.getStatus().toString()))
                    .andExpect(jsonPath("$[0].price").value(bookingResponseDto.getPrice().doubleValue()))
                    .andExpect(jsonPath("$[0].createdAt").value(bookingResponseDto.getCreatedAt().toString()));
        }

        @Test
        @DisplayName("Без авторизации")
        void shouldReturnForbiddenWhenUserIsAnonymous() throws Exception {
            mockMvc.perform(get("/api/bookings/my"))
                    .andExpect(status().isForbidden());

            verifyNoInteractions(bookingService);
        }
    }
}
