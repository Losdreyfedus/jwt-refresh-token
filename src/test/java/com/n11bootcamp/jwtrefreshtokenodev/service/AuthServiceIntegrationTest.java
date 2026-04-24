package com.n11bootcamp.jwtrefreshtokenodev.service;

import com.n11bootcamp.jwtrefreshtokenodev.dto.request.LoginRequest;
import com.n11bootcamp.jwtrefreshtokenodev.dto.request.RegisterRequest;
import com.n11bootcamp.jwtrefreshtokenodev.exception.UserAlreadyExistsException;
import com.n11bootcamp.jwtrefreshtokenodev.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;


@SpringBootTest
@ActiveProfiles("test")
@Transactional
class AuthServiceIntegrationTest {

    @Autowired
    private AuthService authService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();
    }

    @Test
    void testRegisterUserSuccess() {
        // Arrange
        RegisterRequest request = new RegisterRequest();
        request.setUsername("testuser");
        request.setEmail("test@example.com");
        request.setPassword("password123");
        request.setRole("user");

        // Act
        authService.registerUser(request);

        // Assert
        assertTrue(userRepository.existsByUsername("testuser"));
        assertTrue(userRepository.existsByEmail("test@example.com"));
    }

    @Test
    void testRegisterUserWithDuplicateUsername() {
        // Arrange
        RegisterRequest request1 = new RegisterRequest();
        request1.setUsername("testuser");
        request1.setEmail("test1@example.com");
        request1.setPassword("password123");
        request1.setRole("user");

        RegisterRequest request2 = new RegisterRequest();
        request2.setUsername("testuser");
        request2.setEmail("test2@example.com");
        request2.setPassword("password123");
        request2.setRole("user");

        // Act & Assert
        authService.registerUser(request1);
        
        UserAlreadyExistsException exception = assertThrows(
                UserAlreadyExistsException.class,
                () -> authService.registerUser(request2)
        );
        
        assertTrue(exception.getMessage().contains("username"));
        assertEquals("testuser", exception.getValue());
    }

    @Test
    void testRegisterUserWithDuplicateEmail() {
        // Arrange
        RegisterRequest request1 = new RegisterRequest();
        request1.setUsername("testuser1");
        request1.setEmail("test@example.com");
        request1.setPassword("password123");
        request1.setRole("user");

        RegisterRequest request2 = new RegisterRequest();
        request2.setUsername("testuser2");
        request2.setEmail("test@example.com");
        request2.setPassword("password123");
        request2.setRole("user");

        // Act & Assert
        authService.registerUser(request1);
        
        UserAlreadyExistsException exception = assertThrows(
                UserAlreadyExistsException.class,
                () -> authService.registerUser(request2)
        );
        
        assertTrue(exception.getMessage().contains("email"));
        assertEquals("test@example.com", exception.getValue());
    }

    @Test
    void testAuthenticateUserSuccess() {
        // Arrange
        RegisterRequest registerRequest = new RegisterRequest();
        registerRequest.setUsername("testuser");
        registerRequest.setEmail("test@example.com");
        registerRequest.setPassword("password123");
        registerRequest.setRole("user");
        authService.registerUser(registerRequest);

        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUsername("testuser");
        loginRequest.setPassword("password123");

        // Act
        var response = authService.authenticateUser(loginRequest);

        // Assert
        assertNotNull(response.getToken());
        assertNotNull(response.getRefreshToken());
        assertEquals("testuser", response.getUsername());
        assertEquals("test@example.com", response.getEmail());
    }
}
