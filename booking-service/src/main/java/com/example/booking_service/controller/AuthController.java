package com.example.booking_service.controller;

import com.example.booking_service.dto.request.AuthRequestDto;
import com.example.booking_service.dto.request.UserRequestDto;
import com.example.booking_service.dto.response.AuthResponseDto;
import com.example.booking_service.dto.response.UserResponseDto;
import com.example.booking_service.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public AuthResponseDto loginUser(@Valid @RequestBody AuthRequestDto requestDTO) {
       return authService.login(requestDTO);
    }

    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping("/register")
    public UserResponseDto registerUser(@Valid @RequestBody UserRequestDto requestDto){
       return authService.register(requestDto);
    }
}
