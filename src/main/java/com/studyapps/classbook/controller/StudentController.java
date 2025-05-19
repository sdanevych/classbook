package com.studyapps.classbook.controller;

import com.studyapps.classbook.dto.student.StudentCreateRequestDto;
import com.studyapps.classbook.dto.student.StudentResponseDto;
import com.studyapps.classbook.exception.UserAlreadyExistsException;
import com.studyapps.classbook.service.StudentService;
import com.studyapps.classbook.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/v1/students")
@RequiredArgsConstructor
public class StudentController {
    private final StudentService studentService;
    private final UserService userService;

    @PostMapping
    public ResponseEntity<StudentResponseDto> createStudent(@RequestBody @Valid StudentCreateRequestDto requestDto) {
        String email = requestDto.userCreateRequestDto().email();
        String username = requestDto.userCreateRequestDto().username();

        List<String> errors = new ArrayList<>();
        if (userService.checkEmailExists(email)) {
            errors.add(String.format("Email %s is already taken.", email));
        }
        if (userService.checkUsernameExists(username)) {
            errors.add(String.format("Username %s is already taken.", username));
        }
        if (!errors.isEmpty()) {
            throw new UserAlreadyExistsException(String.join("\n", errors));
        }

        StudentResponseDto responseDto = studentService.createStudent(requestDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(responseDto);
    }
}
