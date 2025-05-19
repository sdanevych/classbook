package com.studyapps.classbook.service;

import com.studyapps.classbook.dto.grade.GradeCreateRequestDto;
import com.studyapps.classbook.dto.grade.GradeResponseDto;
import com.studyapps.classbook.dto.grade.StudentGradesRequestDto;

import java.util.List;

public interface GradeService {
    GradeResponseDto createGrade(GradeCreateRequestDto createRequestDTO);

    List<GradeResponseDto> getStudentGrades(StudentGradesRequestDto gradesRequestDto);
}
