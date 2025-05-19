package com.studyapps.classbook.dto.grade;

import java.time.LocalDate;
import java.util.UUID;

public record GradeResponseDto(
        UUID id,
        UUID studentId,
        UUID subjectId,
        UUID teacherId,
        String subjectName,
        String studentFirstName,
        String studentLastName,
        String teacherFirstName,
        String teacherLastName,
        Byte gradeValue,
        LocalDate gradeDate
        ) {}