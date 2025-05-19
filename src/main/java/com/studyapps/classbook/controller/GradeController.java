package com.studyapps.classbook.controller;

import com.studyapps.classbook.dto.grade.GradeCreateRequestDto;
import com.studyapps.classbook.dto.grade.GradeResponseDto;
import com.studyapps.classbook.dto.grade.StudentGradesRequestDto;
import com.studyapps.classbook.service.GradeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/v1/grades")
@RequiredArgsConstructor
public class GradeController {
    private final GradeService gradeService;

    @PostMapping
    public ResponseEntity<GradeResponseDto> createGrade(@RequestBody @Valid GradeCreateRequestDto requestDto) {
        log.info("POST /api/v1/grades - Creating grade: {}", requestDto);
        GradeResponseDto responseDto = gradeService.createGrade(requestDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(responseDto);
    }

    @GetMapping
    public ResponseEntity<List<GradeResponseDto>> getStudentGrades(
            @RequestParam(required = false) UUID studentId,
            @RequestParam(required = false) UUID subjectId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate
    ) {
        StudentGradesRequestDto gradesRequestDto = new StudentGradesRequestDto(studentId, subjectId, startDate, endDate);
        List<GradeResponseDto> gradeResponseDtoList = gradeService.getStudentGrades(gradesRequestDto);
        return ResponseEntity.ok(gradeResponseDtoList);
    }
}
