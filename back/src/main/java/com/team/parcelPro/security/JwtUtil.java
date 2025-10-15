/**
 * @Author: Anurag Srivastav
 * 
 * JWT utility class for handling JSON Web Token operations.
 * Provides methods to generate, validate and extract information from JWT tokens.
 */
package com.team.parcelPro.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import java.security.Key;
import java.util.Date;

@Component
public class JwtUtil {
    
    /** JWT secret key from application properties */
    @Value("${jwt.secret}")
    private String secret;
    
    /** JWT expiration time in milliseconds */
    @Value("${jwt.expiration}")
    private Long expiration;
    
    /**
     * Creates signing key from secret string
     * @return Key object for JWT signing
     */
    private Key getSigningKey() {
        return Keys.hmacShaKeyFor(secret.getBytes());
    }
    
    /**
     * Generates JWT token with email and role
     * @param email User email address
     * @param role User role (CUSTOMER/ADMIN)
     * @return JWT token string
     */
    public String generateToken(String email, String role) {
        return Jwts.builder()
                .setSubject(email)
                .claim("role", role)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(getSigningKey())
                .compact();
    }
    
    /**
     * Extracts email from JWT token
     * @param token JWT token string
     * @return Email address from token
     * @throws RuntimeException if token is expired or invalid
     */
    public String getEmailFromToken(String token) {
        try {
            return Jwts.parserBuilder()
                    .setSigningKey(getSigningKey())
                    .build()
                    .parseClaimsJws(token)
                    .getBody()
                    .getSubject();
        } catch (ExpiredJwtException e) {
            throw new RuntimeException("Token expired", e);
        } catch (JwtException | IllegalArgumentException e) {
            throw new RuntimeException("Invalid token", e);
        }
    }

    /**
     * Extracts user role from JWT token
     * @param token JWT token string
     * @return User role (CUSTOMER/ADMIN)
     */
    public String getRoleFromToken(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody()
                .get("role", String.class);
    }
    
    /**
     * Validates if JWT token is valid and not expired
     * @param token JWT token string
     * @return true if token is valid, false otherwise
     */
    public boolean validateToken(String token) {
        try {
            Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }
}