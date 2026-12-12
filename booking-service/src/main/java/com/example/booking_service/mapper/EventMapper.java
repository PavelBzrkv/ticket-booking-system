package com.example.booking_service.mapper;

import com.example.booking_service.dto.request.EventRequestDto;
import com.example.booking_service.dto.response.EventResponseDto;
import com.example.booking_service.entity.Event;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface EventMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    Event toEntity(EventRequestDto requestDto);

    EventResponseDto toResponseDto(Event event);

}
