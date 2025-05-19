package com.studyapps.classbook.mapper;

import com.studyapps.classbook.dto.user.UserCreateRequestDto;
import com.studyapps.classbook.dto.user.UserResponseDto;
import com.studyapps.classbook.dto.user.UserUpdateRequestDto;
import com.studyapps.classbook.model.User;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface UserMapper {
    User toEntity(UserCreateRequestDto userCreateRequestDto);

    UserResponseDto toResponseDto(User entity);

    void updateUserFromDto(UserUpdateRequestDto dto, @MappingTarget User user);
}
