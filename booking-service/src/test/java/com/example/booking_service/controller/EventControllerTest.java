package com.example.booking_service.controller;

import com.example.booking_service.dto.request.EventRequestDto;
import com.example.booking_service.dto.response.EventResponseDto;
import com.example.booking_service.exception.ResourceNotFoundException;
import com.example.booking_service.security.CustomUserDetailsService;
import com.example.booking_service.security.JwtService;
import com.example.booking_service.security.SecurityConfig;
import com.example.booking_service.service.EventService;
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

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(EventController.class)
@Import(SecurityConfig.class)
public class EventControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private EventService eventService;

    @MockitoBean
    JwtService jwtService;

    @MockitoBean
    CustomUserDetailsService customUserDetailsService;

    private EventRequestDto eventRequestDto;
    private EventResponseDto eventResponseDto;

    @BeforeEach
    void setUp() {
        eventRequestDto = new EventRequestDto();
        eventRequestDto.setTitle("Концерт Алсу");
        eventRequestDto.setLocation("ДК Ленина");
        eventRequestDto.setEventDate(LocalDateTime.of(2027, 2, 17, 19, 30, 01));

        eventResponseDto = new EventResponseDto();
        eventResponseDto.setId(1L);
        eventResponseDto.setTitle("Концерт Алсу");
        eventResponseDto.setLocation("ДК Ленина");
        eventResponseDto.setEventDate(LocalDateTime.of(2027, 2, 17, 19, 30, 01));
    }

    @Nested
    @DisplayName("Создание события (createEvent)")
    @WithMockUser(roles = "ADMIN")
    class CreateEvent {

        @Test
        @DisplayName("Успешное создание события")
        void shouldCreateEventSuccessfully() throws Exception {
            when(eventService.createEvent(any(EventRequestDto.class))).thenReturn(eventResponseDto);

            String jsonString = objectMapper.writeValueAsString(eventRequestDto);

            mockMvc.perform(post("/api/events")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonString))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.id").value(eventResponseDto.getId()))
                    .andExpect(jsonPath("$.title").value(eventResponseDto.getTitle()))
                    .andExpect(jsonPath("$.location").value(eventResponseDto.getLocation()))
                    .andExpect(jsonPath("$.eventDate").value(eventResponseDto.getEventDate().toString()));

            verify(eventService).createEvent(any());
        }

        @Test
        @DisplayName("Запрет создания события для обычного пользователя")
        @WithMockUser(roles = "USER")
        void shouldCreateEventIsForbidden() throws Exception {
            String jsonString = objectMapper.writeValueAsString(eventRequestDto);

            mockMvc.perform(post("/api/events")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonString))
                    .andExpect(status().isForbidden());
            verifyNoInteractions(eventService);
        }

        @Test
        @DisplayName("Ошибка валидации при пустом title")
        void shouldReturnBadRequestWhenTitleIsInvalid() throws Exception {
            eventRequestDto.setTitle("");

            String jsonString = objectMapper.writeValueAsString(eventRequestDto);

            mockMvc.perform(post("/api/events")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonString))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(eventService);
        }

        @Test
        @DisplayName("Ошибка валидации при пустом location")
        void shouldReturnBadRequestWhenLocationIsInvalid() throws Exception {
            eventRequestDto.setLocation("");

            String jsonString = objectMapper.writeValueAsString(eventRequestDto);

            mockMvc.perform(post("/api/events")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonString))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(eventService);
        }

        @Test
        @DisplayName("Ошибка валидации при некорректной eventDate")
        void shouldReturnBadRequestWhenEventDateIsInvalid() throws Exception {
            eventRequestDto.setEventDate(LocalDateTime.of(2025, 1, 1, 1, 1, 1));

            String jsonString = objectMapper.writeValueAsString(eventRequestDto);

            mockMvc.perform(post("/api/events")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonString))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(eventService);
        }
    }

    @Nested
    @DisplayName("Получение событий (getAllEvents)")
    class GetAllEvents {

        @Test
        @DisplayName("Получение списка всех событий")
        void shouldGetAllEventsSuccessfully() throws Exception {
            when(eventService.getAllEvents()).thenReturn(List.of(eventResponseDto));

            mockMvc.perform(get("/api/events"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(1))
                    .andExpect(jsonPath("$[0].id").value(eventResponseDto.getId()))
                    .andExpect(jsonPath("$[0].title").value(eventResponseDto.getTitle()))
                    .andExpect(jsonPath("$[0].location").value(eventResponseDto.getLocation()))
                    .andExpect(jsonPath("$[0].eventDate").value(eventResponseDto.getEventDate().toString()));
        }
    }

    @Nested
    @DisplayName("Получение события по id (getEventById)")
    class GetEventById {

        @Test
        @DisplayName("Успешное получение события")
        void shouldGetEventByIdSuccessfully() throws Exception {
            when(eventService.getEventById(1L)).thenReturn(eventResponseDto);

            mockMvc.perform(get("/api/events/{id}", 1L))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(eventResponseDto.getId()))
                    .andExpect(jsonPath("$.title").value(eventResponseDto.getTitle()))
                    .andExpect(jsonPath("$.location").value(eventResponseDto.getLocation()))
                    .andExpect(jsonPath("$.eventDate").value(eventResponseDto.getEventDate().toString()));
        }

        @Test
        @DisplayName("Событие не найдено")
        void shouldGetEventByIdNotFound() throws Exception {
            when(eventService.getEventById(99999L))
                    .thenThrow(new ResourceNotFoundException("Мероприятие с ID " + 99999L + " не найдено"));

            mockMvc.perform(get("/api/events/{id}", 99999L))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.message").value("Мероприятие с ID 99999 не найдено"));
        }
    }
}
