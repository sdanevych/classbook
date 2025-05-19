package com.studyapps.classbook.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.studyapps.classbook.dto.grade.GradeCreateRequestDto;
import com.studyapps.classbook.dto.grade.GradeResponseDto;
import com.studyapps.classbook.dto.grade.StudentGradesRequestDto;
import com.studyapps.classbook.service.GradeService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(GradeController.class)
@AutoConfigureMockMvc(addFilters = false)
class GradeControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private GradeService gradeService;

    @Test
    void createGrade_whenValidRequest_thenReturnsCreatedAndBody() throws Exception {
        UUID studentId = UUID.randomUUID();
        UUID subjectId = UUID.randomUUID();
        UUID teacherId = UUID.randomUUID();
        Byte gradeValue = 10;
        LocalDate gradeDate = LocalDate.now();

        UUID gradeId = UUID.randomUUID();
        String subjectName = "Maths";
        String studentFirstName = "John";
        String studentLastName = "Doe";
        String teacherFirstName = "Alison";
        String teacherLastName = "Becker";

        GradeCreateRequestDto gradeCreateRequestDto = new GradeCreateRequestDto(
                studentId, subjectId, teacherId, gradeValue, gradeDate);

        GradeResponseDto gradeResponseDto = new GradeResponseDto(gradeId, studentId,
                subjectId, teacherId, subjectName, studentFirstName, studentLastName,
                teacherFirstName, teacherLastName, gradeValue, gradeDate);

        when(gradeService.createGrade(gradeCreateRequestDto)).thenReturn(gradeResponseDto);

        mockMvc.perform(post("/api/v1/grades")
                        .contentType((MediaType.APPLICATION_JSON))
                        .content(objectMapper.writeValueAsString(gradeCreateRequestDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(gradeId.toString()))
                .andExpect(jsonPath("$.studentId").value(studentId.toString()))
                .andExpect(jsonPath("$.subjectId").value(subjectId.toString()))
                .andExpect(jsonPath("$.teacherId").value(teacherId.toString()))
                .andExpect(jsonPath("$.gradeValue").value(gradeValue.toString()))
                .andExpect(jsonPath("$.gradeDate").value(gradeDate.toString()))
                .andExpect(jsonPath("$.subjectName").value(subjectName))
                .andExpect(jsonPath("$.studentFirstName").value(studentFirstName))
                .andExpect(jsonPath("$.studentLastName").value(studentLastName))
                .andExpect(jsonPath("$.teacherFirstName").value(teacherFirstName))
                .andExpect(jsonPath("$.teacherLastName").value(teacherLastName));
    }

    @Test
    void getStudentGrades_withoutParams_returnsOkAndBody() throws Exception {
        UUID gradeId = UUID.randomUUID();
        GradeResponseDto responseDto = new GradeResponseDto(gradeId, UUID.randomUUID(), UUID.randomUUID(),
                UUID.randomUUID(),"Mathematics", "Alice", "Johnson",
                "Robert", "Smith", (byte) (8), LocalDate.now());

        when(gradeService.getStudentGrades(any(StudentGradesRequestDto.class)))
                .thenReturn(List.of(responseDto));

        mockMvc.perform(get("/api/v1/grades"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(1))
                .andExpect(jsonPath("$[0].id").value(responseDto.id().toString()));
    }

    @Test
    void getStudentGrades_withParams_passesParamsToService() throws Exception {
        UUID studentId = UUID.randomUUID();
        UUID subjectId = UUID.randomUUID();
        LocalDate startDate = LocalDate.now().minusDays(7);
        LocalDate endDate = LocalDate.now();

        when(gradeService.getStudentGrades(any(StudentGradesRequestDto.class)))
                .thenReturn(List.of());

        mockMvc.perform(get("/api/v1/grades")
                        .param("studentId", studentId.toString())
                        .param("subjectId", subjectId.toString())
                        .param("startDate", startDate.toString())
                        .param("endDate", endDate.toString()))
                .andExpect(status().isOk());

        ArgumentCaptor<StudentGradesRequestDto> captor = ArgumentCaptor.forClass(StudentGradesRequestDto.class);
        verify(gradeService).getStudentGrades(captor.capture());

        StudentGradesRequestDto capturedRequestDto = captor.getValue();
        assertEquals(studentId, capturedRequestDto.studentId());
        assertEquals(subjectId, capturedRequestDto.subjectId());
        assertEquals(startDate, capturedRequestDto.startDate());
        assertEquals(endDate, capturedRequestDto.endDate());
    }
}