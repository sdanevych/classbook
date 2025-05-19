package com.studyapps.classbook.mapper;

import com.studyapps.classbook.dto.student.StudentCreateRequestDto;
import com.studyapps.classbook.dto.student.StudentResponseDto;
import com.studyapps.classbook.dto.user.UserCreateRequestDto;
import com.studyapps.classbook.model.Student;
import com.studyapps.classbook.model.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
class StudentMapperTest {
    @Autowired
    private StudentMapper studentMapper;

    @Test
    void toEntity_whenValidStudentCreateRequestDto_thenMappedToEntity() {
        UserCreateRequestDto userCreateRequestDto = new UserCreateRequestDto(
                "testuser",
                "password123",
                "Test",
                "User",
                "test@example.com",
                User.Role.STUDENT
        );

        StudentCreateRequestDto studentCreateRequestDto = new StudentCreateRequestDto(
                userCreateRequestDto,
                "9A",
                LocalDate.of(2011, 06, 20)
        );

        Student student = studentMapper.toEntity(studentCreateRequestDto);

        assertNotNull(student);
        assertNotNull(student.getUser());
        assertEquals(userCreateRequestDto.username(), student.getUser().getUsername());
        assertEquals(userCreateRequestDto.firstName(), student.getUser().getFirstName());
        assertEquals(userCreateRequestDto.lastName(), student.getUser().getLastName());
        assertEquals(userCreateRequestDto.email(), student.getUser().getEmail());
        assertEquals(userCreateRequestDto.role(), student.getUser().getRole());
        assertEquals(studentCreateRequestDto.className(), student.getClassName());
        assertEquals(studentCreateRequestDto.birthdate(), student.getBirthdate());
    }

    @Test
    void toResponseDto_whenValidStudentEntity_thenMappedToResponseDto() {
        User user = new User();
        user.setId(UUID.randomUUID());
        user.setUsername("testuser");
        user.setFirstName("Test");
        user.setLastName("User");
        user.setEmail("test@example.com");
        user.setRole(User.Role.STUDENT);

        Student student = new Student();
        student.setUser(user);
        student.setId(UUID.randomUUID());
        student.setClassName("9A");
        student.setAverageGrade(BigDecimal.valueOf(8.75));
        student.setBirthdate(LocalDate.of(2011, 06, 20));

        StudentResponseDto studentResponseDto = studentMapper.toResponseDto(student);

        assertNotNull(studentResponseDto);
        assertEquals(student.getId(), studentResponseDto.id());
        assertEquals(student.getClassName(), studentResponseDto.className());
        assertEquals(student.getAverageGrade(), studentResponseDto.averageGrade());
        assertEquals(student.getBirthdate(), studentResponseDto.birthdate());
        assertEquals(user.getId(), studentResponseDto.userResponseDto().id());
        assertEquals(user.getUsername(), studentResponseDto.userResponseDto().username());
        assertEquals(user.getFirstName(), studentResponseDto.userResponseDto().firstName());
        assertEquals(user.getLastName(), studentResponseDto.userResponseDto().lastName());
        assertEquals(user.getEmail(), studentResponseDto.userResponseDto().email());
        assertEquals(user.getRole(), studentResponseDto.userResponseDto().role());
    }
}