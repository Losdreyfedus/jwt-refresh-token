package com.n11bootcamp.jwtrefreshtokenodev.service;

import com.n11bootcamp.jwtrefreshtokenodev.dto.request.TokenRefreshRequest;
import com.n11bootcamp.jwtrefreshtokenodev.entity.RefreshToken;
import com.n11bootcamp.jwtrefreshtokenodev.exception.TokenRefreshException;
import com.n11bootcamp.jwtrefreshtokenodev.repository.RefreshTokenRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class RefreshTokenServiceIntegrationTest {

    @Autowired
    private RefreshTokenService refreshTokenService;

    @Autowired
    private RefreshTokenRepository refreshTokenRepository;

    private Long testUserId = 1L;

    @BeforeEach
    void setUp() {
        // Her test öncesi Redis'i temizle
        refreshTokenRepository.deleteAll();
    }

    @Test
    void testCreateRefreshToken() {
        // Act
        RefreshToken token = refreshTokenService.createRefreshToken(testUserId);

        // Assert
        assertNotNull(token.getToken());
        assertEquals(testUserId, token.getUserId());
        assertNotNull(token.getExpiresAt());
        assertNotNull(token.getCreatedAt());
        assertTrue(refreshTokenService.findByToken(token.getToken()).isPresent());
    }

    @Test
    void testVerifyExpirationReturnsToken() {
        // Arrange
        RefreshToken createdToken = refreshTokenService.createRefreshToken(testUserId);

        // Act
        RefreshToken verifiedToken = refreshTokenService.verifyExpiration(createdToken);

        // Assert
        assertEquals(createdToken.getToken(), verifiedToken.getToken());
        assertEquals(createdToken.getUserId(), verifiedToken.getUserId());
    }

    @Test
    void testVerifyExpirationThrowsExceptionWhenExpired() {
        // Arrange
        RefreshToken createdToken = refreshTokenService.createRefreshToken(testUserId);
        // Token'ı geçmişe set et (süresi dolu)
        createdToken.setExpiresAt(LocalDateTime.now().minusDays(1));
        refreshTokenRepository.save(createdToken);

        // Act & Assert
        TokenRefreshException exception = assertThrows(TokenRefreshException.class,
                () -> refreshTokenService.verifyExpiration(createdToken));
        assertTrue(exception.getMessage().contains("süresi dolmuş"));
    }

    @Test
    void testFindByTokenExists() {
        // Arrange
        RefreshToken createdToken = refreshTokenService.createRefreshToken(testUserId);

        // Act
        var foundToken = refreshTokenService.findByToken(createdToken.getToken());

        // Assert
        assertTrue(foundToken.isPresent());
        assertEquals(createdToken.getToken(), foundToken.get().getToken());
    }

    @Test
    void testFindByTokenNotExists() {
        // Act
        var foundToken = refreshTokenService.findByToken("non-existent-token");

        // Assert
        assertFalse(foundToken.isPresent());
    }

    @Test
    void testDeleteByUserId() {
        // Arrange
        RefreshToken token = refreshTokenService.createRefreshToken(testUserId);
        String tokenString = token.getToken();
        assertTrue(refreshTokenService.findByToken(tokenString).isPresent());

        // Act
        refreshTokenService.deleteByUserId(testUserId);

        // Give Redis time to delete
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // Assert
        assertFalse(refreshTokenService.findByToken(tokenString).isPresent(), 
                "Token should be deleted after deleteByUserId");
    }

    @Test
    void testTokenExpirationCheck() {
        // Arrange
        RefreshToken token = refreshTokenService.createRefreshToken(testUserId);

        // Act & Assert - Token henüz expire olmamalı
        assertFalse(token.isExpired());

        // Token'ı geçmişe set et
        token.setExpiresAt(LocalDateTime.now().minusDays(1));

        // Token artık expired olmalı
        assertTrue(token.isExpired());
    }

    @Test
    void testTokenRefreshFlowWithInvalidToken() {
        // Arrange - GlobalExceptionHandler tarafından handle edilen senaryo
        TokenRefreshRequest invalidRequest = new TokenRefreshRequest();
        invalidRequest.setRefreshToken("invalid-token");

        // Assert
        assertFalse(refreshTokenService.findByToken("invalid-token").isPresent());
    }
}
