package com.studyapps.classbook.dto.student;

import com.studyapps.classbook.dto.user.UserResponseDto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record StudentResponseDto(
        UserResponseDto userResponseDto,
        UUID id,
        String className,
        BigDecimal averageGrade,
        LocalDate birthdate
) {}
