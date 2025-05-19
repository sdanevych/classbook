package com.studyapps.classbook.dto.grade;

import java.time.LocalDate;
import java.util.UUID;

public record StudentGradesRequestDto(
        UUID studentId,
        UUID subjectId,
        LocalDate startDate,
        LocalDate endDate
) {}
