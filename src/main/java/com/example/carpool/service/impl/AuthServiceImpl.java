package com.example.carpool.service.impl;

import com.example.carpool.model.binding.AuthResponseDTO;
import com.example.carpool.model.binding.LoginDTO;
import com.example.carpool.model.entity.RefreshToken;
import com.example.carpool.model.entity.User;
import com.example.carpool.repository.RefreshTokenRepository;
import com.example.carpool.repository.UserRepository;
import com.example.carpool.service.AuthService;
import com.example.carpool.service.JwtService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;

@Service
public class AuthServiceImpl implements AuthService {

    @Autowired
    private AuthenticationManager authenticationManager;
    @Autowired
    private RefreshTokenRepository refreshTokenRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private JwtService jwtService;

    @Override
    public AuthResponseDTO login(LoginDTO loginDTO) {
        // 01 - Authenticate the user
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginDTO.getUsername(),
                        loginDTO.getPassword()
                )
        );

        // 02 - Store authentication in the SecurityContextHolder
        SecurityContextHolder.getContext().setAuthentication(authentication);

        // 03 - Retrieve the user
        User user = userRepository.findByUsername(loginDTO.getUsername())
                .orElseThrow(() -> new IllegalArgumentException("Invalid username or password"));

        // 04 - Generate the JWT token and the refresh token
        String token = jwtService.generateToken(authentication);
        String refreshToken = jwtService.generateRefreshToken(authentication);
        Instant expiryDate = Instant.now().plus(Duration.ofDays(30));

        // Creates or updates the refresh token
        createOrUpdateRefreshToken(user, refreshToken, expiryDate);

        // Create the response
        return new AuthResponseDTO(token, refreshToken);
    }

    @Override
    public RefreshToken createOrUpdateRefreshToken(User user, String newToken, Instant newExpiryDate) {
        Optional<RefreshToken> existingToken = refreshTokenRepository.findByUser(user);

        if (existingToken.isPresent()) {
            // Updates the old token
            RefreshToken refreshToken = existingToken.get();
            refreshToken.setToken(newToken);
            refreshToken.setExpiryDate(newExpiryDate);
            return refreshTokenRepository.save(refreshToken);
        } else {
            // Creates a new token
            RefreshToken refreshToken = new RefreshToken();
            refreshToken.setToken(newToken);
            refreshToken.setExpiryDate(newExpiryDate);
            refreshToken.setUser(user);
            return refreshTokenRepository.save(refreshToken);
        }
    }

//    @Override
//    public void deleteRefreshTokenForUser(User user) {
//        refreshTokenRepository.deleteByUser(user);
//    }
//
//    @Override
//    public AuthResponseDTO refreshToken(RefreshTokenRequest refreshTokenRequest) {
//        // 01 - Extract the username from the refresh token
//        String userName = jwtService.extractUsername(refreshTokenRequest.getToken());
//
//        // 02 - Check if the user exists in the database
//        User user = userRepository.findByUsername(userName).orElseThrow(() ->
//                new RuntimeException("User not found"));
//
//        // 03 - Check the validity of the refresh token
//        RefreshToken refreshToken = refreshTokenRepository.findByUser(user)
//                .orElseThrow(() -> new RuntimeException("No refresh token found for user"));
//
//        if (refreshToken.getExpiryDate().isBefore(Instant.now())) {
//            refreshTokenRepository.delete(refreshToken);
//            throw new RuntimeException("Refresh token expired");
//        }
//
//        if (!jwtService.isTokenValid(refreshTokenRequest.getToken(), user.getUsername())) {
//            throw new RuntimeException("Invalid refresh token");
//        }
//
//        UserDetails userDetails = new org.springframework.security.core.userdetails.User(
//                user.getUsername(),
//                user.getPassword(),
//                getAuthorities(user.getRoles()) // Или просто Collections.singleton(new SimpleGrantedAuthority("ROLE_USER"))
//        );
//
//        // 04 - Create a manual authentication to generate a new token
//        Authentication authentication = new UsernamePasswordAuthenticationToken(
//                user.getUsername(),
//                null,  // Credentials are null here because it is token based authentication
//                null
//        );
//
//        // 05 - Generate a new JWT token
//        String newAccessToken = jwtService.generateToken(authentication);
//
//        // Generate a new refresh token
//        String newRefreshToken = jwtService.generateRefreshToken(authentication);
//
//        // Update the refresh token in the database
//        refreshToken.setToken(newRefreshToken);
//        refreshToken.setExpiryDate(Instant.now().plusSeconds(86400)); // 24 hours
//        refreshTokenRepository.save(refreshToken);
//
//        // Create the response containing the new JWT token and the refresh token
//       // If you generate a new refresh token
//        return new AuthResponseDTO(newAccessToken, newRefreshToken);
//
//    }
}
