package com.n11bootcamp.jwtrefreshtokenodev.service;

import com.n11bootcamp.jwtrefreshtokenodev.dto.request.LoginRequest;
import com.n11bootcamp.jwtrefreshtokenodev.dto.request.RegisterRequest;
import com.n11bootcamp.jwtrefreshtokenodev.entity.RefreshToken;
import com.n11bootcamp.jwtrefreshtokenodev.exception.UserAlreadyExistsException;
import com.n11bootcamp.jwtrefreshtokenodev.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;

/**
 * AuthService iş mantığı test'leri (register ve authenticate).
 * RefreshTokenService @MockBean ile mock'lanmıştır.
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class AuthServiceTest {

    @Autowired
    private AuthService authService;

    @Autowired
    private UserRepository userRepository;

    @MockBean
    private RefreshTokenService refreshTokenService;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();
    }

    @Test
    void register_Success() {
        // Arrange
        RegisterRequest request = new RegisterRequest();
        request.setUsername("newuser");
        request.setEmail("newuser@test.com");
        request.setPassword("pass123");
        request.setRole("user");

        // Act
        authService.registerUser(request);

        // Assert
        assertTrue(userRepository.existsByUsername("newuser"));
        assertTrue(userRepository.existsByEmail("newuser@test.com"));
    }

    @Test
    void register_WithDuplicateUsername_ThrowsUserAlreadyExistsException() {
        // Arrange
        RegisterRequest req1 = new RegisterRequest();
        req1.setUsername("duplicate");
        req1.setEmail("email1@test.com");
        req1.setPassword("pass123");
        req1.setRole("user");

        RegisterRequest req2 = new RegisterRequest();
        req2.setUsername("duplicate");
        req2.setEmail("email2@test.com");
        req2.setPassword("pass123");
        req2.setRole("user");

        authService.registerUser(req1);

        // Act & Assert
        UserAlreadyExistsException ex = assertThrows(UserAlreadyExistsException.class,
                () -> authService.registerUser(req2));
        assertEquals("username", ex.getField());
        assertEquals("duplicate", ex.getValue());
    }

    @Test
    void register_WithDuplicateEmail_ThrowsUserAlreadyExistsException() {
        // Arrange
        RegisterRequest req1 = new RegisterRequest();
        req1.setUsername("user1");
        req1.setEmail("same@test.com");
        req1.setPassword("pass123");
        req1.setRole("user");

        RegisterRequest req2 = new RegisterRequest();
        req2.setUsername("user2");
        req2.setEmail("same@test.com");
        req2.setPassword("pass123");
        req2.setRole("user");

        authService.registerUser(req1);

        // Act & Assert
        UserAlreadyExistsException ex = assertThrows(UserAlreadyExistsException.class,
                () -> authService.registerUser(req2));
        assertEquals("email", ex.getField());
        assertEquals("same@test.com", ex.getValue());
    }

    @Test
    void authenticate_Success_ReturnsJwtAndRefreshToken() {
        // Arrange
        RegisterRequest registerReq = new RegisterRequest();
        registerReq.setUsername("testuser");
        registerReq.setEmail("test@test.com");
        registerReq.setPassword("pass123");
        registerReq.setRole("user");
        authService.registerUser(registerReq);

        // Mock refresh token
        RefreshToken mockToken = new RefreshToken("mock-uuid-token", 1L);
        when(refreshTokenService.createRefreshToken(anyLong())).thenReturn(mockToken);

        LoginRequest loginReq = new LoginRequest();
        loginReq.setUsername("testuser");
        loginReq.setPassword("pass123");

        // Act
        var response = authService.authenticateUser(loginReq);

        // Assert
        assertNotNull(response.getToken());
        assertNotNull(response.getRefreshToken());
        assertEquals("testuser", response.getUsername());
        assertEquals("test@test.com", response.getEmail());
    }
}
