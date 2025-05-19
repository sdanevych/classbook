package com.studyapps.classbook.service.impl;

import com.studyapps.classbook.dto.grade.GradeCreateRequestDto;
import com.studyapps.classbook.dto.grade.GradeResponseDto;
import com.studyapps.classbook.dto.grade.StudentGradesRequestDto;
import com.studyapps.classbook.mapper.GradeMapper;
import com.studyapps.classbook.model.Grade;
import com.studyapps.classbook.model.Student;
import com.studyapps.classbook.model.Subject;
import com.studyapps.classbook.model.Teacher;
import com.studyapps.classbook.repository.GradeRepository;
import com.studyapps.classbook.repository.StudentRepository;
import com.studyapps.classbook.repository.SubjectRepository;
import com.studyapps.classbook.repository.TeacherRepository;
import com.studyapps.classbook.service.GradeService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@RequiredArgsConstructor
@Service
public class GradeServiceImpl implements GradeService {
    private final GradeRepository gradeRepository;
    private final StudentRepository studentRepository;
    private final SubjectRepository subjectRepository;
    private final TeacherRepository teacherRepository;
    private final GradeMapper gradeMapper;

    @Override
    @PreAuthorize("hasRole('TEACHER')")
    public GradeResponseDto createGrade(GradeCreateRequestDto createRequestDTO) {
        Student student = studentRepository.findById(createRequestDTO.studentId())
                .orElseThrow(() -> {
                    log.warn("Student not found: {}", createRequestDTO.studentId());
                    return new EntityNotFoundException("Student not found");
                });
        Subject subject = subjectRepository.findById(createRequestDTO.subjectId())
                .orElseThrow(() -> {
                    log.warn("Subject not found: {}", createRequestDTO.subjectId());
                    return new EntityNotFoundException("Subject not found");
                });
        Teacher teacher = teacherRepository.findById(createRequestDTO.teacherId())
                .orElseThrow(() -> {
                    log.warn("Teacher not found: {}", createRequestDTO.teacherId());
                    return new EntityNotFoundException("Teacher not found");
                });

        Grade grade = gradeMapper.toEntity(createRequestDTO, student, subject, teacher);
        Grade savedGrade = gradeRepository.save(grade);
        log.info("Grade successfully created: {}", savedGrade.getId());
        return gradeMapper.toGradeResponseDto(savedGrade);
    }

    @Override
    public List<GradeResponseDto> getStudentGrades(StudentGradesRequestDto gradesRequestDto) {
        log.debug("Fetching grades with filter: {}", gradesRequestDto);
        Optional<UUID> studentId = Optional.ofNullable(gradesRequestDto.studentId());
        Optional<UUID> subjectId = Optional.ofNullable(gradesRequestDto.subjectId());
        Optional<LocalDate> startDate = Optional.ofNullable(gradesRequestDto.startDate());
        Optional<LocalDate> endDate = Optional.ofNullable(gradesRequestDto.endDate());

        return gradeRepository.findGradesStudentViewByStudentSubjectAndDateRange(
                studentId, subjectId, startDate, endDate);
    }
}
