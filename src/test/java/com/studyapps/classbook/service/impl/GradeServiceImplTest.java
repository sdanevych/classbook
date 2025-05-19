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
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GradeServiceImplTest {
    @Mock
    private GradeRepository gradeRepository;

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private SubjectRepository subjectRepository;

    @Mock
    private TeacherRepository teacherRepository;

    @Mock
    private GradeMapper gradeMapper;

    @InjectMocks
    private GradeServiceImpl gradeService;

    @Test
    @DisplayName("createGrade: should return response GradeResponseDto when GradeCreateRequestDTO is valid")
    void createGrade_whenValidGradeCreateRequestDTO_returnsGradeResponseDto() {
        UUID studentId = UUID.randomUUID();
        UUID subjectId = UUID.randomUUID();
        UUID teacherId = UUID.randomUUID();
        GradeCreateRequestDto gradeCreateRequestDTO = new GradeCreateRequestDto(
                studentId, subjectId, teacherId, (byte) 10, LocalDate.now());
        Student student = mock(Student.class);
        Subject subject = mock(Subject.class);
        Teacher teacher = mock(Teacher.class);
        Grade grade = mock(Grade.class);
        Grade savedGrade = mock(Grade.class);
        GradeResponseDto expectedGradeResponseDto = mock(GradeResponseDto.class);

        when(studentRepository.findById(gradeCreateRequestDTO.studentId())).thenReturn(Optional.of(student));
        when(subjectRepository.findById(gradeCreateRequestDTO.subjectId())).thenReturn(Optional.of(subject));
        when(teacherRepository.findById(gradeCreateRequestDTO.teacherId())).thenReturn(Optional.of(teacher));
        when(gradeMapper.toEntity(gradeCreateRequestDTO, student, subject, teacher)).thenReturn(grade);
        when(gradeRepository.save(grade)).thenReturn(savedGrade);
        when(gradeMapper.toGradeResponseDto(savedGrade)).thenReturn(expectedGradeResponseDto);

        GradeResponseDto actualGradeResponseDto = gradeService.createGrade(gradeCreateRequestDTO);
        assertEquals(expectedGradeResponseDto, actualGradeResponseDto);

        InOrder inOrder = inOrder(studentRepository, subjectRepository, teacherRepository, gradeMapper, gradeRepository);
        inOrder.verify(studentRepository).findById(gradeCreateRequestDTO.studentId());
        inOrder.verify(subjectRepository).findById(gradeCreateRequestDTO.subjectId());
        inOrder.verify(teacherRepository).findById(gradeCreateRequestDTO.teacherId());
        inOrder.verify(gradeMapper).toEntity(gradeCreateRequestDTO, student, subject, teacher);
        inOrder.verify(gradeRepository).save(grade);
        inOrder.verify(gradeMapper).toGradeResponseDto(savedGrade);
        verifyNoMoreInteractions(studentRepository, subjectRepository, teacherRepository, gradeMapper, gradeRepository);
    }

    @Test
    @DisplayName("createGrade: should throw exception with correct description when student not found")
    void createGrade_whenStudentNotFound_throwsException() {
        UUID studentId = UUID.randomUUID();
        GradeCreateRequestDto dto = new GradeCreateRequestDto(studentId, UUID.randomUUID(), UUID.randomUUID(), (byte) 5, LocalDate.now());

        when(studentRepository.findById(studentId)).thenReturn(Optional.empty());

        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class,
                () -> gradeService.createGrade(dto));

        assertEquals("Student not found", exception.getMessage());
    }

    @Test
    void getStudentGrades_whenAllFieldsPresent_returnsExpectedList() {
        UUID studentId = UUID.randomUUID();
        UUID subjectId = UUID.randomUUID();
        LocalDate startDate = LocalDate.of(2025, 1, 15);
        LocalDate endDate = LocalDate.of(2025, 3, 31);

        StudentGradesRequestDto gradesRequestDto = new StudentGradesRequestDto(
                studentId, subjectId, startDate, endDate
        );

        List<GradeResponseDto> expectedGrades = List.of(
                mock(GradeResponseDto.class),
                mock(GradeResponseDto.class)
        );

        when(gradeRepository.findGradesStudentViewByStudentSubjectAndDateRange(
                Optional.of(studentId),
                Optional.of(subjectId),
                Optional.of(startDate),
                Optional.of(endDate)
        )).thenReturn(expectedGrades);

        List<GradeResponseDto> actualGrades = gradeService.getStudentGrades(gradesRequestDto);

        assertEquals(expectedGrades, actualGrades);

        verify(gradeRepository).findGradesStudentViewByStudentSubjectAndDateRange(
                Optional.of(studentId),
                Optional.of(subjectId),
                Optional.of(startDate),
                Optional.of(endDate)
        );

        verifyNoMoreInteractions(gradeRepository);
    }

    @Test
    void getStudentGrades_withNullFilters_shouldPassEmptyOptionalsToRepository() {
        UUID studentId = UUID.randomUUID();
        StudentGradesRequestDto dto = new StudentGradesRequestDto(
                studentId, null, null, null
        );

        List<GradeResponseDto> expectedGrades = List.of(mock(GradeResponseDto.class));
        when(gradeRepository.findGradesStudentViewByStudentSubjectAndDateRange(
                Optional.of(studentId),
                Optional.empty(),
                Optional.empty(),
                Optional.empty()
        )).thenReturn(expectedGrades);

        List<GradeResponseDto> actualGrades = gradeService.getStudentGrades(dto);

        assertEquals(expectedGrades, actualGrades);
        verify(gradeRepository).findGradesStudentViewByStudentSubjectAndDateRange(
                Optional.of(studentId),
                Optional.empty(),
                Optional.empty(),
                Optional.empty()
        );
        verifyNoMoreInteractions(gradeRepository);
    }
}