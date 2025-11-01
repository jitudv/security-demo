package com.security_demo.services;

import io.jsonwebtoken.*;
public interface JwtService {

    public String generateToken(String username  , String role);
    public Claims extractClaims(String token);

    String refreshAccessToken(String refreshToken);

    void invalidateToken(String token);

    String extractUsername(String token);

    String extractRoles(String token);

    boolean isTokenValid(String token);
}
