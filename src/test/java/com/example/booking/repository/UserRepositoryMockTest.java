package com.example.booking.repository;

import com.example.booking.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UserRepositoryMockTest {

    @Mock
    private UserRepository repo;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    // ----------------------------------------------------
    // TEST findByUsername() - Found
    // ----------------------------------------------------
    @Test
    void testFindByUsername_Found() {

        User user = User.builder()
                .id(1L)
                .username("test@gmail.com")
                .password("pwd")
                .fullName("Test User")
                .roles(Set.of("ROLE_USER"))
                .build();

        when(repo.findByUsername("test@gmail.com")).thenReturn(Optional.of(user));

        Optional<User> result = repo.findByUsername("test@gmail.com");

        assertTrue(result.isPresent());
        assertEquals("test@gmail.com", result.get().getUsername());
    }

    // ----------------------------------------------------
    // TEST findByUsername() - Not Found
    // ----------------------------------------------------
    @Test
    void testFindByUsername_NotFound() {

        when(repo.findByUsername("missing@gmail.com")).thenReturn(Optional.empty());

        Optional<User> result = repo.findByUsername("missing@gmail.com");

        assertFalse(result.isPresent());
    }

    // ----------------------------------------------------
    // TEST save() - Mocked
    // ----------------------------------------------------
    @Test
    void testSaveUser() {

        User user = User.builder()
                .username("new@gmail.com")
                .password("pwd")
                .fullName("New User")
                .roles(Set.of("ROLE_USER"))
                .build();

        User saved = User.builder()
                .id(10L)
                .username("new@gmail.com")
                .password("pwd")
                .fullName("New User")
                .roles(Set.of("ROLE_USER"))
                .build();

        when(repo.save(any(User.class))).thenReturn(saved);

        User result = repo.save(user);

        assertNotNull(result.getId());
        assertEquals("new@gmail.com", result.getUsername());
    }
}
