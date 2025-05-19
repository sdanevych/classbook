package com.studyapps.classbook.repository;

import com.studyapps.classbook.annotation.RealDbDataJpaTest;
import com.studyapps.classbook.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@RealDbDataJpaTest
class UserRepositoryTest {
    @Autowired
    private UserRepository userRepository;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = new User(null, "john_doe", "pa$$word",
                "John", "Doe", "john.doe@example.com", User.Role.STUDENT);
        userRepository.save(testUser);
    }

    @Test
    void findByEmail_whenUserExists_returnsUser() {
        Optional<User> foundUser = userRepository.findByEmail("john.doe@example.com");
        assertTrue(foundUser.isPresent());
        assertEquals("john.doe@example.com", foundUser.get().getEmail());
        assertEquals("john_doe", foundUser.get().getUsername());
    }

    @Test
    void findByEmail_whenUserDoesNotExist_returnsEmptyOptional() {
        Optional<User> foundUser = userRepository.findByEmail("nonexistent@example.com");
        assertFalse(foundUser.isPresent());
    }
}