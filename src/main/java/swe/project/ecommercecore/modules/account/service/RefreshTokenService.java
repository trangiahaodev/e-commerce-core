/*
 * @ (#) RefreshTokenService.java    1.0     01/07/2026
 * Copyright (c) 2026 IUH. All rights reserved.
 */

package swe.project.ecommercecore.modules.account.service;


/*
 * @description:
 * @authors: Hao, Gia Tran
 * @version:     1.0
 * @created:    01/07/2026
 */

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import swe.project.ecommercecore.modules.account.entity.RefreshToken;
import swe.project.ecommercecore.modules.account.entity.User;
import swe.project.ecommercecore.modules.account.repository.RefreshTokenRepository;
import swe.project.ecommercecore.modules.account.repository.UserRepository;

import java.time.Instant;
import java.util.UUID;

@Service
public class RefreshTokenService {
    @Value("${jwt.refreshExpiration}")
    private Long refreshTokenDurationMs;

    @Autowired
    private RefreshTokenRepository refreshTokenRepository;

    @Autowired
    private UserRepository userRepository;

    // 1. Generate new refresh token and save to DB
    public RefreshToken createRefreshToken(String userId) {
        // 1. Find the user
        User user = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("User not found"));

        // 2. Check if a token ALREADY exists for this user
        RefreshToken refreshToken = refreshTokenRepository.findByUser(user)
                .orElse(new RefreshToken()); // If not, create a new blank one

        // 3. Update the fields (whether it is new or existing)
        refreshToken.setUser(user);
        refreshToken.setToken(UUID.randomUUID().toString()); // Generate the new random token
        refreshToken.setExpiryDate(Instant.now().plusMillis(refreshTokenDurationMs)); // Set new expiration (e.g., 24 hours)

        // 4. Save it back to the database.
        // If it already had an ID, Hibernate will safely run an UPDATE instead of an INSERT!
        return refreshTokenRepository.save(refreshToken);
    }

    // 2. Check if refresh token is still valid
    public RefreshToken verifyRefreshToken(RefreshToken token) {
        if (token.getExpiryDate().compareTo(Instant.now()) < 0) {
            refreshTokenRepository.delete(token);
            throw new RuntimeException("Refresh token was expired. Please make a new signin request");
        }
        return token;
    }
}
