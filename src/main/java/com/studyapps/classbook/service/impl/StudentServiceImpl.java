package com.studyapps.classbook.service.impl;

import com.studyapps.classbook.dto.student.StudentCreateRequestDto;
import com.studyapps.classbook.dto.student.StudentResponseDto;
import com.studyapps.classbook.dto.student.StudentUpdateRequestDto;
import com.studyapps.classbook.mapper.StudentMapper;
import com.studyapps.classbook.mapper.UserMapper;
import com.studyapps.classbook.model.Student;
import com.studyapps.classbook.repository.StudentRepository;
import com.studyapps.classbook.service.PasswordService;
import com.studyapps.classbook.service.StudentService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Slf4j
@RequiredArgsConstructor
@Service
public class StudentServiceImpl implements StudentService {
    private final StudentRepository studentRepository;
    private final StudentMapper studentMapper;
    private final UserMapper userMapper;
    private final PasswordService passwordService;

    @Override
    public StudentResponseDto createStudent(StudentCreateRequestDto studentCreateRequestDto) {
        Student student = studentMapper.toEntity(studentCreateRequestDto);

        String rawPassword = student.getUser().getPassword();
        String hashedPassword = passwordService.hashPassword(rawPassword);
        student.getUser().setPassword(hashedPassword);

        student = studentRepository.save(student);
        log.info("Student successfully created: {}", student.getId());
        return studentMapper.toResponseDto(student);
    }

    @Override
    public StudentResponseDto updateStudent(UUID studentId, StudentUpdateRequestDto studentUpdateRequestDto) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> {
                    log.warn("Student not found with id: {}", studentId);
                    return new EntityNotFoundException("Student not found with id: " + studentId);
                });

        studentMapper.updateStudentFromDto(studentUpdateRequestDto, student);
        userMapper.updateUserFromDto(studentUpdateRequestDto.userUpdateRequestDto(), student.getUser());
        Student updatedStudent = studentRepository.save(student);
        log.info("Student successfully updated: {}", updatedStudent.getId());
        return studentMapper.toResponseDto(updatedStudent);
    }
}