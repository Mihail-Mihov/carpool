package com.example.carpool.service.impl;

import com.example.carpool.service.JwtService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

    @Service
    public class JwtServiceImpl implements JwtService {


        @Value("${security.jwt.secret-key}")
        private String secretKey;

        private final long jwtExpiration = 1000 * 60 * 60 * 10; // 10 chasa


        @Override
        public String generateToken(Authentication authentication) {
            return buildToken(authentication, getExpirationTime());
        }

        public long getExpirationTime() {
            return jwtExpiration;
        }

        private String buildToken(Authentication authentication, long expiration) {
            String username = authentication.getName();
            Map<String, Object> claims = new HashMap<>();

            String token = Jwts
                    .builder()
                    .setClaims(claims)
                    .setSubject(username)
                    .setIssuedAt(new Date(System.currentTimeMillis()))
                    .setExpiration(new Date(System.currentTimeMillis() + expiration))
                    .signWith(getSignInKey(), SignatureAlgorithm.HS256)
                    .compact();

            System.out.println(  "SECRET KEY: " + secretKey);
            System.out.println("äuthentication" + authentication.getName() + authentication.getAuthorities());
            return token;

        }

        @Override
        public String generateRefreshToken(Authentication authentication) {
            String username = authentication.getName();

            Map<String, Object> claims = new HashMap<>();
            claims.put("type", "refresh");

            // Добавяне на роли в claims
            claims.put("roles", authentication.getAuthorities().stream()
                    .map(Object::toString)
                    .toList());

            return Jwts.builder()
                    .setClaims(claims)
                    .setSubject(username)
                    .setIssuedAt(new Date(System.currentTimeMillis()))
                    .setExpiration(new Date(System.currentTimeMillis() + getExpirationTime())) // Expiration after 10 chasa
                    .signWith(getSignInKey(), SignatureAlgorithm.HS256)
                    .compact();
        }

        @Override
        public String extractUsername(String token) {
            return extractClaim(token, Claims::getSubject);
        }

        private Date extractExpiration(String token) {
            return extractClaim(token, Claims::getExpiration);
        }

        @Override
        public boolean isTokenValid(String token, String username) {
            final String name =  extractUsername(token);
            return name.equals(username) && extractExpiration(token).after(new Date());
        }

        public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
            final Claims claims = extractAllClaims(token);
            return claimsResolver.apply(claims);
        }

        private Claims extractAllClaims(String token) {
            if (token == null || token.isEmpty()) {
                throw new IllegalArgumentException("Token cannot be null or empty");
            }

            return Jwts
                    .parser()
                    .setSigningKey(getSignInKey())
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
        }

        private Key getSignInKey() {
            byte[] keyBytes = Decoders.BASE64.decode(secretKey);
            return Keys.hmacShaKeyFor(keyBytes);
        }
}
