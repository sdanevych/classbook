package com.studyapps.classbook.dto.student;

import com.studyapps.classbook.dto.user.UserCreateRequestDto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record StudentCreateRequestDto(
        UserCreateRequestDto userCreateRequestDto,

        @NotBlank(message = "Class name is required")
        @Size(max = 50, message = "Classname must be less than 50 characters")
        String className,

        @NotNull(message = "Must not be null")
        @Past(message = "Birthdate must be in the past")
        LocalDate birthdate
) {}