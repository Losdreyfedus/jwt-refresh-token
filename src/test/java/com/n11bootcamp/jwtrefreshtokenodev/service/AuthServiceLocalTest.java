package com.n11bootcamp.jwtrefreshtokenodev.service;

import com.n11bootcamp.jwtrefreshtokenodev.dto.request.LoginRequest;
import com.n11bootcamp.jwtrefreshtokenodev.dto.request.TokenRefreshRequest;
import com.n11bootcamp.jwtrefreshtokenodev.dto.request.RegisterRequest;
import com.n11bootcamp.jwtrefreshtokenodev.entity.RefreshToken;
import com.n11bootcamp.jwtrefreshtokenodev.exception.UserAlreadyExistsException;
import com.n11bootcamp.jwtrefreshtokenodev.repository.RefreshTokenRepository;
import com.n11bootcamp.jwtrefreshtokenodev.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Lokal Integration Test - Gerçek PostgreSQL + Redis ile çalışır.
 * 
 * Çalıştırmadan önce şunları yapın:
 * 1. docker-compose up -d
 * 2. mvn test -Dtest=AuthServiceLocalTest -P local-test
 * 
 * Ya da doğrudan:
 * mvn test -Dtest=AuthServiceLocalTest --no-transfer-progress
 */
@SpringBootTest
@ActiveProfiles("local-test")
@Transactional
@DisplayName("AuthService - Local Integration Tests (PostgreSQL + Redis)")
class AuthServiceLocalTest {

    @Autowired
    private AuthService authService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RefreshTokenService refreshTokenService;

    @Autowired
    private RefreshTokenRepository refreshTokenRepository;

    @BeforeEach
    void setUp() {
        // Her test öncesi veritabanı ve Redis'i temizle
        refreshTokenRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    @DisplayName("✅ Register user successfully with real PostgreSQL")
    void register_WithRealPostgreSQL_Success() {
        // Arrange
        RegisterRequest request = new RegisterRequest();
        request.setUsername("realdbuser");
        request.setEmail("realdb@test.com");
        request.setPassword("securepass123");
        request.setRole("user");

        // Act
        authService.registerUser(request);

        // Assert
        assertTrue(userRepository.existsByUsername("realdbuser"));
        assertTrue(userRepository.existsByEmail("realdb@test.com"));
    }

    @Test
    @DisplayName("✅ Authenticate user and get JWT + RefreshToken (Redis)")
    void authenticate_ReturnsJwtAndRefreshToken_WithRealRedis() {
        // Arrange
        RegisterRequest registerReq = new RegisterRequest();
        registerReq.setUsername("authuser");
        registerReq.setEmail("auth@test.com");
        registerReq.setPassword("pass123");
        registerReq.setRole("user");
        authService.registerUser(registerReq);

        LoginRequest loginReq = new LoginRequest();
        loginReq.setUsername("authuser");
        loginReq.setPassword("pass123");

        // Act
        var response = authService.authenticateUser(loginReq);

        // Assert - JWT alındığını kontrol et
        assertNotNull(response.getToken());
        assertTrue(response.getToken().length() > 50);
        
        // Assert - Refresh token Redis'te depolanmış mı?
        assertNotNull(response.getRefreshToken());
        assertTrue(refreshTokenService.findByToken(response.getRefreshToken()).isPresent());
    }

    @Test
    @DisplayName("✅ Refresh token - Get new JWT from Redis token")
    void refreshToken_WithRealRedis_ReturnsNewJwt() {
        // Arrange - User oluştur ve login yap
        RegisterRequest registerReq = new RegisterRequest();
        registerReq.setUsername("refreshuser");
        registerReq.setEmail("refresh@test.com");
        registerReq.setPassword("pass123");
        registerReq.setRole("user");
        authService.registerUser(registerReq);

        LoginRequest loginReq = new LoginRequest();
        loginReq.setUsername("refreshuser");
        loginReq.setPassword("pass123");
        var initialResponse = authService.authenticateUser(loginReq);

        // Act - Token'ı refresh et
        TokenRefreshRequest refreshReq = new TokenRefreshRequest();
        refreshReq.setRefreshToken(initialResponse.getRefreshToken());
        var refreshedResponse = authService.refreshToken(refreshReq);

        // Assert - Yeni JWT alındığını kontrol et
        assertNotNull(refreshedResponse.getAccessToken());
        assertTrue(refreshedResponse.getAccessToken().length() > 50);
        // Refresh token aynı kalmış mı?
        assertEquals(initialResponse.getRefreshToken(), refreshedResponse.getRefreshToken());
    }

    @Test
    @DisplayName("❌ Duplicate username - UserAlreadyExistsException")
    void register_WithDuplicateUsername_ThrowsException() {
        // Arrange
        RegisterRequest req1 = new RegisterRequest();
        req1.setUsername("duplicate");
        req1.setEmail("email1@test.com");
        req1.setPassword("pass123");
        req1.setRole("user");

        authService.registerUser(req1);

        RegisterRequest req2 = new RegisterRequest();
        req2.setUsername("duplicate");
        req2.setEmail("email2@test.com");
        req2.setPassword("pass123");
        req2.setRole("user");

        // Act & Assert
        UserAlreadyExistsException ex = assertThrows(
                UserAlreadyExistsException.class,
                () -> authService.registerUser(req2)
        );
        assertEquals("username", ex.getField());
        assertEquals("duplicate", ex.getValue());
    }

    @Test
    @DisplayName("❌ Duplicate email - UserAlreadyExistsException")
    void register_WithDuplicateEmail_ThrowsException() {
        // Arrange
        RegisterRequest req1 = new RegisterRequest();
        req1.setUsername("user1");
        req1.setEmail("sameemail@test.com");
        req1.setPassword("pass123");
        req1.setRole("user");

        authService.registerUser(req1);

        RegisterRequest req2 = new RegisterRequest();
        req2.setUsername("user2");
        req2.setEmail("sameemail@test.com");
        req2.setPassword("pass123");
        req2.setRole("user");

        // Act & Assert
        UserAlreadyExistsException ex = assertThrows(
                UserAlreadyExistsException.class,
                () -> authService.registerUser(req2)
        );
        assertEquals("email", ex.getField());
        assertEquals("sameemail@test.com", ex.getValue());
    }
}
