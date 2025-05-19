package com.studyapps.classbook.dto.grade;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.UUID;

public record GradeCreateRequestDto(
        @NotNull(message = "Student id must not be null")
        UUID studentId,

        @NotNull(message = "Subject id must not be null")
        UUID subjectId,

        @NotNull(message = " Teacher id must not be null")
        UUID teacherId,

        @NotNull(message = "Grade value must not be null")
        @Min(1) @Max(15)
        Byte gradeValue,

        @NotNull(message = "Date must not be null")
        LocalDate gradeDate
) {}