package com.studyapps.classbook.utils.jwt;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JwtTokenProviderTest {

    private JwtTokenProvider jwtTokenProvider;

    @BeforeEach
    void setUp() {
        jwtTokenProvider = new JwtTokenProvider();
        jwtTokenProvider.setSecretKey("testSecretKey12345678901234567890");
        jwtTokenProvider.setExpirationInMinutes(30L);
        jwtTokenProvider.setAlgorithm("HmacSHA256");
        jwtTokenProvider.init();
    }

    @Test
    void createTokenAndVerifyToken_whenValidTokenCreated_thenTokenIsVerified() throws Exception {
        String token = jwtTokenProvider.createToken("john_doe", "student");
        assertNotNull(token);
        assertTrue(jwtTokenProvider.verifyToken(token));
    }

    @Test
    void createTokenAndVerifyToken_whenValidTokenCreated_thenUsernameAndRoleAreAvailableFromToken() {
        String username = "alice_baker";
        String role = "teacher";
        String token = jwtTokenProvider.createToken(username, role);

        String usernameFromToken = jwtTokenProvider.getUsername(token);
        String roleFromToken = jwtTokenProvider.getRole(token);

        assertEquals(username, usernameFromToken);
        assertEquals(role, roleFromToken);
    }

    @Test
    void verifyToken_whenInvalidToken_thenReturnsFalse() {
        String fakeToken = "invalid.token";
        boolean isValid = jwtTokenProvider.verifyToken(fakeToken);
        assertFalse(isValid);
    }

    @Test
    void verifyToken_whenExpiredToken_thenReturnsFalse() throws InterruptedException {
        jwtTokenProvider.setExpirationInMinutes(-1L);
        jwtTokenProvider.init();
        String token = jwtTokenProvider.createToken("bob_darrys", "teacher");
        assertFalse(jwtTokenProvider.verifyToken(token));
    }
}