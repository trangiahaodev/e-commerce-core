/*
 * @ (#) CustomLogoutService.java    1.0     10/07/2026
 * Copyright (c) 2026 IUH. All rights reserved.
 */

package swe.project.ecommercecore.modules.auth.service;


import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.jspecify.annotations.Nullable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.logout.LogoutHandler;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import swe.project.ecommercecore.modules.account.entity.User;
import swe.project.ecommercecore.modules.account.repository.RefreshTokenRepository;
import swe.project.ecommercecore.modules.account.repository.UserRepository;

/*
 * @description:
 * @authors: Hao, Gia Tran
 * @version:     1.0
 * @created:    10/07/2026
 */

@Service
public class CustomLogoutService  implements LogoutHandler {
    public final RefreshTokenRepository refreshTokenRepository;
    private final UserRepository userRepository;

    public CustomLogoutService(RefreshTokenRepository refreshTokenRepository, UserRepository userRepository) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional
    public void logout(HttpServletRequest request, HttpServletResponse response, @Nullable Authentication authentication) {
        // 1. Check if the user is actually authenticated
        if (authentication == null || authentication.getPrincipal() == null) {
            return;
        }

        // 2. Extract the user's detail
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();

        // 3. Find the user entity in DB
        User user = userRepository.findUserWithRolesByEmail(userDetails.getUsername());

        if (user != null) {
            // 4. Hard delete the refresh token from DB
            refreshTokenRepository.deleteByUser(user);
        }
    }
}










