package com.n11bootcamp.jwtrefreshtokenodev.controller;

import com.n11bootcamp.jwtrefreshtokenodev.dto.request.LoginRequest;
import com.n11bootcamp.jwtrefreshtokenodev.dto.request.RegisterRequest;
import com.n11bootcamp.jwtrefreshtokenodev.dto.request.TokenRefreshRequest;
import com.n11bootcamp.jwtrefreshtokenodev.dto.response.JwtResponse;
import com.n11bootcamp.jwtrefreshtokenodev.dto.response.MessageResponse;
import com.n11bootcamp.jwtrefreshtokenodev.dto.response.TokenRefreshResponse;
import com.n11bootcamp.jwtrefreshtokenodev.security.service.UserDetailsImpl;
import com.n11bootcamp.jwtrefreshtokenodev.service.AuthService;
import com.n11bootcamp.jwtrefreshtokenodev.service.RefreshTokenService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final RefreshTokenService refreshTokenService;

    public AuthController(AuthService authService, RefreshTokenService refreshTokenService) {
        this.authService = authService;
        this.refreshTokenService = refreshTokenService;
    }

    @PostMapping("/register")
    public ResponseEntity<MessageResponse> registerUser(@Valid @RequestBody RegisterRequest signUpRequest) {
        authService.registerUser(signUpRequest);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new MessageResponse("Kullanıcı başarıyla kaydedildi!"));
    }

    @PostMapping("/login")
    public ResponseEntity<JwtResponse> authenticateUser(@Valid @RequestBody LoginRequest loginRequest) {
        JwtResponse response = authService.authenticateUser(loginRequest);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/refreshtoken")
    public ResponseEntity<TokenRefreshResponse> refreshtoken(@Valid @RequestBody TokenRefreshRequest request) {
        TokenRefreshResponse response = authService.refreshToken(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/logout")
    public ResponseEntity<MessageResponse> logout(@AuthenticationPrincipal UserDetailsImpl userDetails) {
        if (userDetails != null) {
            refreshTokenService.deleteByUserId(userDetails.getId());
            return ResponseEntity.ok(new MessageResponse("Çıkış başarılı oldu! Refresh token'lar iptal edildi."));
        }
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(new MessageResponse("Kullanıcı kimlik doğrulaması başarısız!"));
    }
}