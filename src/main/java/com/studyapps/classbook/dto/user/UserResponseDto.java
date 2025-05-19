package com.studyapps.classbook.dto.user;

import com.studyapps.classbook.model.User;

import java.util.UUID;

public record UserResponseDto(
        UUID id,
        String username,
        String firstName,
        String lastName,
        String email,
        User.Role role
) {}

