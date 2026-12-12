package com.example.booking_service.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class EventResponseDto {

    private Long id;

    private String title;

    private String description;

    private String location;

    private LocalDateTime eventDate;

    private  LocalDateTime createdAt;
}
