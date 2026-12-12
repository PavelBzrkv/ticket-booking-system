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
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;


@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserDetailsService userDetailsService;
    private final JwtService jwtService;

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;


    public AuthResponseDto login(AuthRequestDto request) {
        // Проверяем email и пароль через стандартный механизм Spring Security
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(
                request.getEmail(), request.getPassword()));

        // Если пароль верный, загружаем UserDetails и генерируем JWT-токен
        UserDetails userDetails = userDetailsService.loadUserByUsername(request.getEmail());
        String token = jwtService.generateToken(userDetails);

        return new AuthResponseDto(token);
    }

    @Transactional
    public UserResponseDto register(UserRequestDto requestDto){
        if (userRepository.existsByEmail(requestDto.getEmail())) {
            throw new UserAlreadyExistsException("Такой email уже существует");
        }

        User userEntity = userMapper.toEntity(requestDto);
        userEntity.setPassword(passwordEncoder.encode(requestDto.getPassword()));
        User savedUser = userRepository.save(userEntity);
        return userMapper.toResponseDto(savedUser);
    }
}
