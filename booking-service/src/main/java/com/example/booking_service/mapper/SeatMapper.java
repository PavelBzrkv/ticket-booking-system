package com.example.booking_service.mapper;

import com.example.booking_service.dto.request.SeatRequestDto;
import com.example.booking_service.dto.response.SeatResponseDto;
import com.example.booking_service.entity.Seat;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface SeatMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "event", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "version", ignore = true)
    Seat toEntity(SeatRequestDto requestDto);

    @Mapping(target = "eventId", source = "event.id")
    SeatResponseDto toResponseDto(Seat seat);
}
