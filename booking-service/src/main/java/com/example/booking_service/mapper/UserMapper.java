package com.example.booking_service.mapper;

import com.example.booking_service.dto.request.UserRequestDto;
import com.example.booking_service.dto.response.UserResponseDto;
import com.example.booking_service.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UserMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "role", ignore = true)
    @Mapping(target = "password", ignore = true)
    User toEntity(UserRequestDto requestDto);

    UserResponseDto toResponseDto(User user);
}
