package com.example.booking_service.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SeatRequestDto {

    @NotNull
    @Min(1)
    private Integer rowNumber;

    @NotNull
    @Min(1)
    private Integer seatNumber;

    @NotNull
    @DecimalMin("0.01")
    private BigDecimal price;
}
