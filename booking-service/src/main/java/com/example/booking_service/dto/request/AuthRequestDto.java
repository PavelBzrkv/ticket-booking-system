package com.example.booking_service.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AuthRequestDto {

    @NotBlank(message = "Эл.почта не может быть пустой")
    @Email(message = "Некорректный формат эл. почты")
    private String email;

    @NotBlank(message = "Пароль не может быть пустым")
    private String password;
}
