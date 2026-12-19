package com.example.booking_service.controller;

import com.example.booking_service.dto.request.AuthRequestDto;
import com.example.booking_service.dto.request.UserRequestDto;
import com.example.booking_service.dto.response.AuthResponseDto;
import com.example.booking_service.dto.response.UserResponseDto;
import com.example.booking_service.exception.UserAlreadyExistsException;
import com.example.booking_service.security.CustomUserDetailsService;
import com.example.booking_service.security.JwtService;
import com.example.booking_service.security.SecurityConfig;
import com.example.booking_service.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthController.class)
@Import(SecurityConfig.class)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private AuthService authService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private CustomUserDetailsService userDetailsService;

    private AuthRequestDto authRequestDto;
    private AuthResponseDto authResponseDto;
    private UserRequestDto userRequestDto;
    private UserResponseDto userResponseDto;

    @BeforeEach
    void setUp() {
        authRequestDto = new AuthRequestDto();
        authRequestDto.setEmail("Ivan@mail.com");
        authRequestDto.setPassword("1234567");

        userRequestDto = new UserRequestDto();
        userRequestDto.setUsername("Ivan");
        userRequestDto.setEmail("Ivan@mail.com");
        userRequestDto.setPassword("1234567");

        userResponseDto = new UserResponseDto();
        userResponseDto.setId(1L);
        userResponseDto.setUsername("Ivan");
        userResponseDto.setEmail("Ivan@mail.com");

        authResponseDto = new AuthResponseDto();
        authResponseDto.setToken("token");
    }

    @Nested
    @DisplayName("Аутентификация пользователя (loginUser)")
    class LoginUserTests {

        @Test
        @DisplayName("Успешная аутентификация пользователя")
        void shouldLoginUserSuccessfully() throws Exception {
            when(authService.login(any(AuthRequestDto.class))).thenReturn(authResponseDto);

            String jsonString = objectMapper.writeValueAsString(authRequestDto);

            mockMvc.perform(post("/api/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonString))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.token").value(authResponseDto.getToken()));
        }

        @Test
        @DisplayName("Ошибка валидации при входе (400 Bad Request)")
        void shouldBadRequestLoginUser() throws Exception {
            authRequestDto.setEmail("");

            String invalidJson = objectMapper.writeValueAsString(authRequestDto);

            mockMvc.perform(post("/api/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(invalidJson))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(authService);
        }
    }

    @Nested
    @DisplayName("Регистрация пользователя (registerUser)")
    class RegisterUserTests {

        @Test
        @DisplayName("Успешная регистрация пользователя")
        void shouldRegisterUserSuccessfully() throws Exception {
            when(authService.register(any(UserRequestDto.class))).thenReturn(userResponseDto);

            String jsonString = objectMapper.writeValueAsString(userRequestDto);

            mockMvc.perform(post("/api/auth/register")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonString))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.id").value(userResponseDto.getId()))
                    .andExpect(jsonPath("$.username").value(userResponseDto.getUsername()))
                    .andExpect(jsonPath("$.email").value(userResponseDto.getEmail()));
        }

        @Test
        @DisplayName("Ошибка валидации (400 Bad Request)")
        void shouldBadRequestRegisterUser() throws Exception {
            userRequestDto.setPassword("");

            String invalidJson = objectMapper.writeValueAsString(userRequestDto);

            mockMvc.perform(post("/api/auth/register")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(invalidJson))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(authService);
        }

        @Test
        @DisplayName("Дубликат email (409 Conflict)")
        void shouldThrowUserAlreadyExistsExceptionRegisterUser() throws Exception {
            when(authService.register(any(UserRequestDto.class)))
                    .thenThrow(new UserAlreadyExistsException("Такой email уже существует"));

            String jsonString = objectMapper.writeValueAsString(userRequestDto);

            mockMvc.perform(post("/api/auth/register")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonString))
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.message").value("Такой email уже существует"))
                    .andExpect(jsonPath("$.statusCode").value(409));
        }
    }
}
