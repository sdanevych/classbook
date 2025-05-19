package com.studyapps.classbook.mapper;

import com.studyapps.classbook.dto.user.UserCreateRequestDto;
import com.studyapps.classbook.dto.user.UserResponseDto;
import com.studyapps.classbook.dto.user.UserUpdateRequestDto;
import com.studyapps.classbook.model.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
class UserMapperTest {
    @Autowired
    private UserMapper userMapper;
    @Test
    void toEntity_whenValidUserCreateRequestDto_thenMappedToEntity() {
        UserCreateRequestDto requestDto = new UserCreateRequestDto(
                "testuser",
                "password123",
                "Test",
                "User",
                "test@example.com",
                User.Role.STUDENT
        );

        User user = userMapper.toEntity(requestDto);

        assertNotNull(user);
        assertEquals(requestDto.username(), user.getUsername());
        assertEquals(requestDto.firstName(), user.getFirstName());
        assertEquals(requestDto.lastName(), user.getLastName());
        assertEquals(requestDto.email(), user.getEmail());
        assertEquals(requestDto.role(), user.getRole());
    }

    @Test
    void toResponseDto_whenValidUserEntity_thenMappedToResponseDto() {
        User user = new User();
        user.setId(UUID.randomUUID());
        user.setUsername("testuser");
        user.setFirstName("Test");
        user.setLastName("User");
        user.setEmail("test@example.com");
        user.setRole(User.Role.STUDENT);

        UserResponseDto dto = userMapper.toResponseDto(user);

        assertNotNull(dto);
        assertEquals(user.getId(), dto.id());
        assertEquals(user.getUsername(), dto.username());
        assertEquals(user.getFirstName(), dto.firstName());
        assertEquals(user.getLastName(), dto.lastName());
        assertEquals(user.getEmail(), dto.email());
        assertEquals(user.getRole(), dto.role());
    }

    @Test
    void updateUserFromDto_shouldUpdateUserFields() {
        User user = new User();
        user.setUsername("oldUser");
        user.setFirstName("OldFirst");
        user.setLastName("OldLast");
        user.setEmail("old@example.com");
        user.setRole(User.Role.STUDENT);

        String newUsername = "newUser";
        String newFirstName = "newFirst";
        String newLastName = "newLast";
        String newEmail = "new@email.com";

        UserUpdateRequestDto updateRequestDto = new UserUpdateRequestDto(
                newUsername, newFirstName, newLastName, newEmail);

        userMapper.updateUserFromDto(updateRequestDto, user);

        assertEquals(newUsername, user.getUsername());
        assertEquals(newFirstName, user.getFirstName());
        assertEquals(newLastName, user.getLastName());
        assertEquals(newEmail, user.getEmail());
    }
}