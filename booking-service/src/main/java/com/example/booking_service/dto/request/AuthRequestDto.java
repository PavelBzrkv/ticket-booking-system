package com.example.booking_service.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AuthRequestDto {

    @NotBlank(message = "Эл.почта не может быть пустой")
    private String email;

    @NotBlank(message = "Пароль не может быть пустым")
    private String password;
}
