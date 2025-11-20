package com.example.booking.dto;

import java.util.Set;

public class UserResponse {

    private Long id;
    private String username;
    private String fullName;
    private Set<String> roles;
    private String token;

    public UserResponse(Long id, String username, String fullName, Set<String> roles, String token) {
        this.id = id;
        this.username = username;
        this.fullName = fullName;
        this.roles = roles;
        this.token = token;
    }

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getFullName() {
        return fullName;
    }

    public Set<String> getRoles() {
        return roles;
    }

    public String getToken() {
        return token;
    }
}
