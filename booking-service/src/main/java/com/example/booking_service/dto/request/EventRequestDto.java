package com.example.booking_service.dto.request;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class EventRequestDto {

    @NotBlank
    private String title;

    private String description;

    @NotBlank
    private String location;

    @NotNull
    @Future
    private LocalDateTime eventDate;
}
