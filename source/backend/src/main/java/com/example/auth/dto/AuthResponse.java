package com.example.auth.dto;

public record AuthResponse(String token, String tokenType, String name, String email) {

    public AuthResponse(String token, String name, String email) {
        this(token, "Bearer", name, email);
    }
}
