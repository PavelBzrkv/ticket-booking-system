package com.example.booking_service.dto.response;

import com.example.booking_service.entity.BookingStatus;
import com.example.booking_service.entity.SeatStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class BookingResponseDto {

    private Long id;

    private Long userId;

    private Long seatId;

    private Long eventId;

    private String eventTitle;

    private Integer rowNumber;

    private Integer seatNumber;

    private BigDecimal price;

    private BookingStatus status;

    private LocalDateTime expiresAt;

    private LocalDateTime createdAt;
}
