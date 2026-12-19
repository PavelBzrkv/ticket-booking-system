package com.example.booking_service.service;

import com.example.booking_service.dto.request.AuthRequestDto;
import com.example.booking_service.dto.request.UserRequestDto;
import com.example.booking_service.dto.response.AuthResponseDto;
import com.example.booking_service.dto.response.UserResponseDto;
import com.example.booking_service.entity.User;
import com.example.booking_service.exception.UserAlreadyExistsException;
import com.example.booking_service.mapper.UserMapper;
import com.example.booking_service.repository.UserRepository;
import com.example.booking_service.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("Тестирование AuthService")
public class AuthServiceTest {

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private UserDetailsService userDetailsService;

    @Mock
    private JwtService jwtService;

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserMapper userMapper;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AuthService authService;

    private UserRequestDto userRequestDto;
    private UserResponseDto userResponseDto;
    private AuthRequestDto authRequestDto;
    private UserDetails userDetails;
    private AuthResponseDto authResponseDto;

    @BeforeEach
    void setUp() {
        userRequestDto = new UserRequestDto();
        userRequestDto.setUsername("Ivan");
        userRequestDto.setEmail("Ivan@mail.com");
        userRequestDto.setPassword("1234567");

        userResponseDto = new UserResponseDto();
        userResponseDto.setId(1L);
        userResponseDto.setUsername("Ivan");
        userResponseDto.setEmail("Ivan@mail.com");

        authRequestDto = new AuthRequestDto();
        authRequestDto.setEmail("Ivan@mail.com");
        authRequestDto.setPassword("1234567");

        userDetails = mock(UserDetails.class);

        authResponseDto = new AuthResponseDto();
        authResponseDto.setToken("token");
    }

    @Nested
    @DisplayName("Аутентификация (login)")
    class LoginTests {

        @Test
        @DisplayName("Успешный вход пользователя")
        void shouldLoginSuccessfully() {
            when(userDetailsService.loadUserByUsername(authRequestDto.getEmail())).thenReturn(userDetails);
            when(jwtService.generateToken(userDetails)).thenReturn("token");

            AuthResponseDto result = authService.login(authRequestDto);

            assertNotNull(result);
            assertEquals(authResponseDto, result);
            verify(authenticationManager).authenticate(any());
        }

        @Test
        @DisplayName("Выброс исключения при неверном логине или пароле")
        void shouldThrowBadCredentialsExceptionLogin() {
            when(authenticationManager.authenticate(any()))
                    .thenThrow(BadCredentialsException.class);

            assertThrows(BadCredentialsException.class,
                    () -> authService.login(authRequestDto));

            verify(userDetailsService, never()).loadUserByUsername(any());
            verify(jwtService, never()).generateToken(any());
        }
    }

    @Nested
    @DisplayName("Регистрация пользователя")
    class RegisterTests {

        @Test
        @DisplayName("Успешная регистрация нового пользователя")
        void shouldRegisterSuccessfully() {
            User user = new User();
            when(userRepository.existsByEmail(userRequestDto.getEmail())).thenReturn(false);
            when(userMapper.toEntity(userRequestDto)).thenReturn(user);
            when(passwordEncoder.encode(userRequestDto.getPassword())).thenReturn("1234567");
            when(userRepository.save(user)).thenReturn(user);
            when(userMapper.toResponseDto(user)).thenReturn(userResponseDto);

            UserResponseDto actualResponseDto = authService.register(userRequestDto);

            assertNotNull(actualResponseDto);
            assertEquals("1234567", user.getPassword());
            assertEquals(userResponseDto, actualResponseDto);

            verify(userRepository).save(any());
        }

        @Test
        @DisplayName("Выброс исключения при регистрации с уже существующим email")
        void shouldThrowUserAlreadyExistsExceptionRegister() {
            when(userRepository.existsByEmail(userRequestDto.getEmail())).thenReturn(true);

            assertThrows(UserAlreadyExistsException.class, () -> authService.register(userRequestDto));

            verify(userMapper, never()).toEntity(any());
            verify(passwordEncoder, never()).encode(any());
            verify(userRepository, never()).save(any());
            verify(userMapper, never()).toResponseDto(any());
        }
    }
}
