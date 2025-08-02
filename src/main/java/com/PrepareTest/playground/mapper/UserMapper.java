package com.PrepareTest.playground.mapper;

import com.PrepareTest.playground.dto.RegisterUserRequest;
import com.PrepareTest.playground.dto.UpdateUserRequest;
import com.PrepareTest.playground.dto.UserDto;
import com.PrepareTest.playground.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface UserMapper {
    @Mapping(target = "createdAt", expression = "java(java.time.LocalDateTime.now())")
    UserDto toDto(User user);

    User toEntity(RegisterUserRequest request);

    void update(UpdateUserRequest request, @MappingTarget User user);
}


