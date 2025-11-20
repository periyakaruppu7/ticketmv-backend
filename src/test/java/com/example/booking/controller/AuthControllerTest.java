package com.example.booking.controller;

import com.example.booking.dto.LoginRequest;
import com.example.booking.dto.RegisterRequest;
import com.example.booking.dto.UserResponse;
import com.example.booking.entity.User;
import com.example.booking.security.JwtUtil;
import com.example.booking.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AuthControllerTest {

    @Mock
    private UserService userService;

    @Mock
    private BCryptPasswordEncoder passwordEncoder;

    @Mock
    private JwtUtil jwtUtil;

    @InjectMocks
    private AuthController authController;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    // ----------------------------------------------------------
    // TEST: REGISTER
    // ----------------------------------------------------------
    @Test
    void testRegister() {

        RegisterRequest req = new RegisterRequest();
        req.setUsername("test@gmail.com");
        req.setPassword("12345");
        req.setFullName("Test User");

        User mockUser = User.builder()
                .id(1L)
                .username("test@gmail.com")
                .password("encoded")
                .fullName("Test User")
                .roles(Set.of("ROLE_USER"))
                .build();

        when(userService.register("test@gmail.com", "12345", "Test User")).thenReturn(mockUser);
        when(jwtUtil.generateToken("test@gmail.com", mockUser.getRoles()))
                .thenReturn("fake-jwt-token");

        ResponseEntity<?> response = authController.register(req);

        assertEquals(200, response.getStatusCodeValue());

        UserResponse body = (UserResponse) response.getBody();
        assertNotNull(body);
        assertEquals("test@gmail.com", body.getUsername());
        assertEquals("fake-jwt-token", body.getToken());
    }

    // ----------------------------------------------------------
    // TEST: LOGIN SUCCESS
    // ----------------------------------------------------------
    @Test
    void testLoginSuccess() {

        LoginRequest req = new LoginRequest();
        req.setUsername("test@gmail.com");
        req.setPassword("123");

        User mockUser = User.builder()
                .id(1L)
                .username("test@gmail.com")
                .password("encodedPassword")
                .fullName("Test User")
                .roles(Set.of("ROLE_USER"))
                .build();

        when(userService.findByUsername("test@gmail.com")).thenReturn(mockUser);
        when(passwordEncoder.matches("123", "encodedPassword")).thenReturn(true);
        when(jwtUtil.generateToken("test@gmail.com", mockUser.getRoles()))
                .thenReturn("jwt-123");

        ResponseEntity<?> response = authController.login(req);

        assertEquals(200, response.getStatusCodeValue());

        UserResponse body = (UserResponse) response.getBody();
        assertNotNull(body);
        assertEquals("jwt-123", body.getToken());
    }

    // ----------------------------------------------------------
    // TEST: LOGIN - USER NOT FOUND
    // ----------------------------------------------------------
    @Test
    void testLoginInvalidUsername() {

        LoginRequest req = new LoginRequest();
        req.setUsername("missing@gmail.com");
        req.setPassword("123");

        when(userService.findByUsername("missing@gmail.com")).thenReturn(null);

        ResponseEntity<?> response = authController.login(req);

        assertEquals(401, response.getStatusCodeValue());
        assertEquals("Invalid username", response.getBody());
    }

    // ----------------------------------------------------------
    // TEST: LOGIN - WRONG PASSWORD
    // ----------------------------------------------------------
    @Test
    void testLoginInvalidPassword() {

        LoginRequest req = new LoginRequest();
        req.setUsername("test@gmail.com");
        req.setPassword("wrong");

        User mockUser = User.builder()
                .id(1L)
                .username("test@gmail.com")
                .password("encodedPassword")
                .fullName("Test User")
                .roles(Set.of("ROLE_USER"))
                .build();

        when(userService.findByUsername("test@gmail.com")).thenReturn(mockUser);
        when(passwordEncoder.matches("wrong", "encodedPassword")).thenReturn(false);

        ResponseEntity<?> response = authController.login(req);

        assertEquals(401, response.getStatusCodeValue());
        assertEquals("Invalid password", response.getBody());
    }
}
