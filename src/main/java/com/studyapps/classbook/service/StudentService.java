package com.studyapps.classbook.service;

import com.studyapps.classbook.dto.student.StudentCreateRequestDto;
import com.studyapps.classbook.dto.student.StudentResponseDto;
import com.studyapps.classbook.dto.student.StudentUpdateRequestDto;

import java.util.UUID;

public interface StudentService {
    StudentResponseDto createStudent(StudentCreateRequestDto request);

    StudentResponseDto updateStudent(UUID studentId, StudentUpdateRequestDto request);
}
