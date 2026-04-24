package com.n11bootcamp.jwtrefreshtokenodev.service;

import com.n11bootcamp.jwtrefreshtokenodev.entity.RefreshToken;
import com.n11bootcamp.jwtrefreshtokenodev.exception.TokenRefreshException;
import com.n11bootcamp.jwtrefreshtokenodev.repository.RefreshTokenRepository;
import com.n11bootcamp.jwtrefreshtokenodev.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class RefreshTokenService {

    @Value("${n11bootcamp.app.jwtRefreshExpirationMs}")
    private Long refreshTokenDurationMs;

    private final RefreshTokenRepository refreshTokenRepository;
    private final UserRepository userRepository;

    public RefreshTokenService(RefreshTokenRepository refreshTokenRepository, UserRepository userRepository) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.userRepository = userRepository;
    }

    public Optional<RefreshToken> findByToken(String token) {
        return refreshTokenRepository.findById(token);
    }

    public RefreshToken createRefreshToken(Long userId) {

        String uuidToken = UUID.randomUUID().toString();

        RefreshToken refreshToken = new RefreshToken(uuidToken, userId);

        return refreshTokenRepository.save(refreshToken);
    }

    public RefreshToken verifyExpiration(RefreshToken token) {
        if (token.isExpired()) {
            refreshTokenRepository.delete(token);
            throw new TokenRefreshException(token.getToken(), 
                    "Token süresi dolmuş! Lütfen tekrar login yapınız.");
        }
        return token;
    }

    public void deleteByUserId(Long userId) {
        List<RefreshToken> tokens = refreshTokenRepository.findByUserId(userId);
        if (tokens != null && !tokens.isEmpty()) {
            refreshTokenRepository.deleteAll(tokens);
        }
    }
}