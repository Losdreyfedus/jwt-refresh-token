package com.n11bootcamp.jwtrefreshtokenodev.service;

import com.n11bootcamp.jwtrefreshtokenodev.dto.request.LoginRequest;
import com.n11bootcamp.jwtrefreshtokenodev.dto.request.RegisterRequest;
import com.n11bootcamp.jwtrefreshtokenodev.dto.request.TokenRefreshRequest;
import com.n11bootcamp.jwtrefreshtokenodev.dto.response.JwtResponse;
import com.n11bootcamp.jwtrefreshtokenodev.dto.response.TokenRefreshResponse;
import com.n11bootcamp.jwtrefreshtokenodev.entity.RefreshToken;
import com.n11bootcamp.jwtrefreshtokenodev.entity.User;
import com.n11bootcamp.jwtrefreshtokenodev.enums.RoleType;
import com.n11bootcamp.jwtrefreshtokenodev.exception.TokenRefreshException;
import com.n11bootcamp.jwtrefreshtokenodev.exception.UserAlreadyExistsException;
import com.n11bootcamp.jwtrefreshtokenodev.exception.UserNotFoundException;
import com.n11bootcamp.jwtrefreshtokenodev.repository.UserRepository;
import com.n11bootcamp.jwtrefreshtokenodev.security.jwt.JwtUtils;
import com.n11bootcamp.jwtrefreshtokenodev.security.service.UserDetailsImpl;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtils jwtUtils;
    private final RefreshTokenService refreshTokenService;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager, JwtUtils jwtUtils,
                       RefreshTokenService refreshTokenService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtUtils = jwtUtils;
        this.refreshTokenService = refreshTokenService;
    }

    @Transactional
    public void registerUser(RegisterRequest signUpRequest) {
        if (userRepository.existsByUsername(signUpRequest.getUsername())) {
            throw new UserAlreadyExistsException("username", signUpRequest.getUsername());
        }

        if (userRepository.existsByEmail(signUpRequest.getEmail())) {
            throw new UserAlreadyExistsException("email", signUpRequest.getEmail());
        }

        RoleType role = RoleType.fromString(signUpRequest.getRole());

        User user = new User(
                signUpRequest.getUsername(),
                signUpRequest.getEmail(),
                passwordEncoder.encode(signUpRequest.getPassword()),
                role
        );

        userRepository.save(user);
    }

    public JwtResponse authenticateUser(LoginRequest loginRequest) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.getUsername(), loginRequest.getPassword()));

        SecurityContextHolder.getContext().setAuthentication(authentication);

        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();

        String jwt = jwtUtils.generateJwtToken(userDetails.getUsername());

        RefreshToken refreshToken = refreshTokenService.createRefreshToken(userDetails.getId());

        String role = userDetails.getAuthorities().iterator().next().getAuthority();

        return new JwtResponse(jwt, refreshToken.getToken(), userDetails.getId(),
                userDetails.getUsername(), userDetails.getEmail(), role);
    }

    public TokenRefreshResponse refreshToken(TokenRefreshRequest request) {
        String requestRefreshToken = request.getRefreshToken();

        return refreshTokenService.findByToken(requestRefreshToken)
                .map(refreshTokenService::verifyExpiration)
                .map(refreshToken -> {
                    User user = userRepository.findById(refreshToken.getUserId())
                            .orElseThrow(() -> new TokenRefreshException(refreshToken.getToken(), "Kullanıcı bulunamadı"));

                    String token = jwtUtils.generateJwtToken(user.getUsername());
                    return new TokenRefreshResponse(token, requestRefreshToken);
                })
                .orElseThrow(() -> new TokenRefreshException(requestRefreshToken,
                        "Refresh token veritabanında bulunamadı!"));
    }
}