package com.example.booking.service;

import com.example.booking.entity.User;
import com.example.booking.repository.UserRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UserServiceTest {

    @Mock
    private UserRepository repo;

    @Mock
    private BCryptPasswordEncoder encoder;

    @InjectMocks
    private UserService userService;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    // ----------------------------------------------------
    // TEST: register()
    // ----------------------------------------------------
    @Test
    void testRegisterUser() {
        String username = "test@gmail.com";
        String rawPassword = "12345";
        String hashedPassword = "encoded12345";

        when(encoder.encode(rawPassword)).thenReturn(hashedPassword);

        User savedUser = User.builder()
                .id(1L)
                .username(username)
                .password(hashedPassword)
                .fullName("Test User")
                .roles(Set.of("ROLE_USER"))
                .build();

        when(repo.save(any(User.class))).thenReturn(savedUser);

        User result = userService.register(username, rawPassword, "Test User");

        assertNotNull(result);
        assertEquals(username, result.getUsername());
        assertEquals(hashedPassword, result.getPassword());
        assertTrue(result.getRoles().contains("ROLE_USER"));

        verify(encoder, times(1)).encode(rawPassword);
        verify(repo, times(1)).save(any(User.class));
    }

    // ----------------------------------------------------
    // TEST: findByUsername()
    // ----------------------------------------------------
    @Test
    void testFindByUsername_Found() {
        User user = new User();
        user.setUsername("test@gmail.com");

        when(repo.findByUsername("test@gmail.com")).thenReturn(Optional.of(user));

        User result = userService.findByUsername("test@gmail.com");

        assertNotNull(result);
        assertEquals("test@gmail.com", result.getUsername());
    }

    @Test
    void testFindByUsername_NotFound() {
        when(repo.findByUsername("unknown@gmail.com")).thenReturn(Optional.empty());

        User result = userService.findByUsername("unknown@gmail.com");

        assertNull(result);
    }

    // ----------------------------------------------------
    // TEST: findById()
    // ----------------------------------------------------
    @Test
    void testFindById_Found() {
        User user = new User();
        user.setId(10L);

        when(repo.findById(10L)).thenReturn(Optional.of(user));

        User result = userService.findById(10L);

        assertNotNull(result);
        assertEquals(10L, result.getId());
    }

    @Test
    void testFindById_NotFound() {
        when(repo.findById(99L)).thenReturn(Optional.empty());

        User result = userService.findById(99L);

        assertNull(result);
    }
}
