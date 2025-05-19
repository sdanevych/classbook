package com.studyapps.classbook.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.studyapps.classbook.dto.student.StudentCreateRequestDto;
import com.studyapps.classbook.dto.student.StudentResponseDto;
import com.studyapps.classbook.dto.user.UserCreateRequestDto;
import com.studyapps.classbook.dto.user.UserResponseDto;
import com.studyapps.classbook.model.User;
import com.studyapps.classbook.service.StudentService;
import com.studyapps.classbook.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.UUID;

import static org.hamcrest.Matchers.hasItems;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(StudentController.class)
@AutoConfigureMockMvc(addFilters = false)
class StudentControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private StudentService studentService;

    @MockBean
    private UserService userService;

    @Test
    void createStudent_whenValidRequest_thenReturnsCreatedAndBody() throws Exception {
        UUID userId = UUID.randomUUID();
        UUID studentId = UUID.randomUUID();

        UserCreateRequestDto userCreateRequestDto = new UserCreateRequestDto("john_doe",
                "password123", "John", "Doe", "john@example.com",
                User.Role.STUDENT);

        StudentCreateRequestDto studentCreateRequestDto = new StudentCreateRequestDto(userCreateRequestDto,
                "10B", LocalDate.of(2010, 1, 1));

        StudentResponseDto responseDto = new StudentResponseDto(
                new UserResponseDto(userId, "john_doe", "John", "Doe",
                        "john@example.com", User.Role.STUDENT), studentId, "10B",
                null, LocalDate.of(2010, 1, 1));

        when(studentService.createStudent(studentCreateRequestDto)).thenReturn(responseDto);

        mockMvc.perform(post("/api/v1/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(studentCreateRequestDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(studentId.toString()))
                .andExpect(jsonPath("$.userResponseDto.username").value("john_doe"))
                .andExpect(jsonPath("$.className").value("10B"));
    }

    @Test
    void createStudent_whenInvalidRequest_thenReturnsBadRequestAndValidationErrors() throws Exception {
        StudentCreateRequestDto invalidRequestDto = new StudentCreateRequestDto(
                null,
                "",
                null
        );

        String invalidRequestJson = objectMapper.writeValueAsString(invalidRequestDto);

        mockMvc.perform(post("/api/v1/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidRequestJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors", hasItems(
                        "className: Class name is required",
                        "birthdate: Must not be null")))
                .andExpect(jsonPath("$.timestamp").exists());
    }
}