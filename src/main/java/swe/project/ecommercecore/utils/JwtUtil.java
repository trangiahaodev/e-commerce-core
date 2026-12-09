/*
 * @ (#) JwtUtil.java    1.0     30/06/2026
 * Copyright (c) 2026 IUH. All rights reserved.
 */

package swe.project.ecommercecore.utils;


/*
 * @description:
 * @authors: Hao, Gia Tran
 * @version:     1.0
 * @created:    30/06/2026
 */
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Component
public class JwtUtil {
    // Get secret key from application.properties
    @Value("${jwt.secret}")
    private String jwtSecret;

    @Value("${jwt.expiration}")
    private long jwtExpiration;

    private SecretKey key;

    // Initializes the key after the class is instantiated and the jwtSecret is injected,
    // preventing the repeated creation of the key and enhancing performance
    @PostConstruct
    public void init() {
        this.key = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
    }

    // 1. Generate JWT Token (The ticket)
    public String generateToken(String username) {
        return Jwts.builder() // Create builder object to build token
                .subject(username) // Create a claim called "sub" (in this case it's username/email)
                .issuedAt(new Date()) // Claim issued time
                .expiration(new Date(System.currentTimeMillis() + jwtExpiration)) // Claim expiration time
                .signWith(key) // Combine Header + Payload + Secret Key in order to create Signature
                .compact(); // Base64UrlEncode --> xxxxx.yyyyy.zzzzz
    }

    // 2. Get username from JWT Token (Extract the content from the token)
    public String getEmailFromToken(String token) {
        return Jwts.parser() // Create a "scan" (parser) object
                .verifyWith(key) // Compare with key
                .build()
                .parseSignedClaims(token) // Parse the token
                .getPayload() // Get the content of the token (payload)
                .getSubject(); // Get "sub" claims (in this case it is username/email)
    }

    // 3. Validate the token
    public boolean validateToken(String token) {
        try {
            // .parseSignedClaims() will throw Exceptions if:
            // - Signature has been tampered
            // - Token has expired
            // - Token has invalid format
            Jwts.parser().verifyWith(key).build().parseSignedClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            System.err.println("Invalid JWT Token: " + e.getMessage());
            return false;
        }
    }


}
























