package com.example.carpool.service;

import org.springframework.security.core.Authentication;

public interface JwtService {

    // String generateToken(String username);
    String generateToken(Authentication authentication);

    String generateRefreshToken(Authentication authentication);

    String extractUsername(String token);

    boolean isTokenValid(String token, String userEmail);
}
