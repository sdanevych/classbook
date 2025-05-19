package com.studyapps.classbook.service.impl;

import com.studyapps.classbook.dto.student.StudentCreateRequestDto;
import com.studyapps.classbook.dto.student.StudentResponseDto;
import com.studyapps.classbook.dto.student.StudentUpdateRequestDto;
import com.studyapps.classbook.dto.user.UserUpdateRequestDto;
import com.studyapps.classbook.mapper.StudentMapper;
import com.studyapps.classbook.mapper.UserMapper;
import com.studyapps.classbook.model.Student;
import com.studyapps.classbook.model.User;
import com.studyapps.classbook.repository.StudentRepository;
import com.studyapps.classbook.service.PasswordService;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StudentServiceImplTest {
    @Mock
    private StudentRepository studentRepository;

    @Mock
    private StudentMapper studentMapper;

    @Mock
    private UserMapper userMapper;

    @Mock
    private PasswordService passwordService;

    @InjectMocks
    private StudentServiceImpl studentService;

    @Test
    void createStudent_whenValidCreateStudentDto_returnsResponseDto() {
        StudentCreateRequestDto studentCreateRequestDto = mock(StudentCreateRequestDto.class);
        Student student = mock(Student.class);
        User user = mock(User.class);
        StudentResponseDto expectedStudentResponseDto = mock(StudentResponseDto.class);
        String rawPassword = "pass123$";
        String hashedPassword = "$2a$10$D0QcbYFz7zjF29Oe5wYoHe4NImjpsrTOdI5s4ixY6ey9H0dZ0KReW";

        when(student.getUser()).thenReturn(user);
        when(student.getUser().getPassword()).thenReturn(rawPassword);
        when(passwordService.hashPassword(rawPassword)).thenReturn(hashedPassword);
        when(studentMapper.toEntity(studentCreateRequestDto)).thenReturn(student);
        when(studentRepository.save(student)).thenReturn(student);
        when(studentMapper.toResponseDto(student)).thenReturn(expectedStudentResponseDto);

        StudentResponseDto actualStudentResponseDto = studentService.createStudent(studentCreateRequestDto);
        assertEquals(expectedStudentResponseDto, actualStudentResponseDto);

        InOrder inOrder = inOrder(studentMapper, studentRepository, passwordService);
        inOrder.verify(studentMapper).toEntity(studentCreateRequestDto);
        inOrder.verify(passwordService).hashPassword(rawPassword);
        inOrder.verify(studentRepository).save(student);
        inOrder.verify(studentMapper).toResponseDto(student);
        verifyNoMoreInteractions(studentMapper, studentRepository);
    }

    @Test
    void updateStudent_whenStudentExists_thenUpdatesAndReturnsResponseDto() {
        UUID studentId = UUID.randomUUID();
        StudentUpdateRequestDto studentUpdateRequestDto = mock(StudentUpdateRequestDto.class);
        UserUpdateRequestDto userUpdateRequestDto = mock(UserUpdateRequestDto.class);

        Student existingStudent = mock(Student.class);
        Student updatedStudent = mock(Student.class);
        StudentResponseDto expectedStudentResponseDto = mock(StudentResponseDto.class);

        when(studentUpdateRequestDto.userUpdateRequestDto()).thenReturn(userUpdateRequestDto);
        when(studentRepository.findById(studentId)).thenReturn(Optional.of(existingStudent));
        when(studentRepository.save(existingStudent)).thenReturn(updatedStudent);
        when(studentMapper.toResponseDto(updatedStudent)).thenReturn(expectedStudentResponseDto);

        StudentResponseDto actualStudentResponseDto = studentService.updateStudent(studentId, studentUpdateRequestDto);
        assertEquals(expectedStudentResponseDto, actualStudentResponseDto);

        InOrder inOrder = inOrder(studentRepository, studentMapper, userMapper);
        inOrder.verify(studentRepository).findById(studentId);
        inOrder.verify(studentMapper).updateStudentFromDto(studentUpdateRequestDto, existingStudent);
        inOrder.verify(userMapper).updateUserFromDto(userUpdateRequestDto, existingStudent.getUser());
        inOrder.verify(studentRepository).save(existingStudent);
        inOrder.verify(studentMapper).toResponseDto(updatedStudent);

        verifyNoMoreInteractions(studentRepository, studentMapper, userMapper);
    }

    @Test
    void updateStudent_whenStudentNotFound_thenThrowsException() {
        UUID studentId = UUID.randomUUID();
        StudentUpdateRequestDto updateDto = mock(StudentUpdateRequestDto.class);

        when(studentRepository.findById(studentId)).thenReturn(Optional.empty());

        EntityNotFoundException exception = assertThrows(
                EntityNotFoundException.class,
                () -> studentService.updateStudent(studentId, updateDto)
        );

        assertEquals("Student not found with id: " + studentId, exception.getMessage());

        verify(studentRepository).findById(studentId);
        verifyNoMoreInteractions(studentRepository, studentMapper, userMapper);
    }
}