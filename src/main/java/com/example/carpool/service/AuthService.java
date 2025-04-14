package com.example.carpool.service;

import com.example.carpool.model.binding.AuthResponseDTO;
import com.example.carpool.model.binding.LoginDTO;
import com.example.carpool.model.binding.RefreshTokenRequest;
import com.example.carpool.model.entity.RefreshToken;
import com.example.carpool.model.entity.User;

import java.time.Instant;

public interface AuthService {

    AuthResponseDTO login(LoginDTO loginDTO);

    AuthResponseDTO refreshToken(RefreshTokenRequest refreshTokenRequest);
    void deleteRefreshTokenForUser(User user);
    RefreshToken createOrUpdateRefreshToken(User user, String newToken, Instant newExpiryDate);
}
