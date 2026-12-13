package com.example.booking_service.dto.response;

import com.example.booking_service.entity.SeatStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SeatResponseDto {

    private Long id;

    private Long eventId;

    private Integer rowNumber;

    private Integer seatNumber;

    private BigDecimal price;

    private SeatStatus status;

}
