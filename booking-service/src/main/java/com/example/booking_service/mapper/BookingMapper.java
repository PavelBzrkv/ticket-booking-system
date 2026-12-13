package com.example.booking_service.mapper;

import com.example.booking_service.dto.response.BookingResponseDto;
import com.example.booking_service.entity.Booking;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface BookingMapper {

    @Mapping(target = "userId", source = "user.id")
    @Mapping(target = "seatId", source = "seat.id")
    @Mapping(target = "rowNumber", source = "seat.rowNumber")
    @Mapping(target = "seatNumber", source = "seat.seatNumber")
    @Mapping(target = "price", source = "seat.price")
    @Mapping(target = "eventId", source = "seat.event.id")
    @Mapping(target = "eventTitle", source = "seat.event.title")
    BookingResponseDto toResponseDto(Booking booking);
}
