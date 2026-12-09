/*
 * @ (#) AuthTokenFilter.java    1.0     30/06/2026
 * Copyright (c) 2026 IUH. All rights reserved.
 */

package swe.project.ecommercecore.modules.auth.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import swe.project.ecommercecore.utils.JwtUtil;

import java.io.IOException;

/*
 * @description:
 * @authors: Hao, Gia Tran
 * @version:     1.0
 * @created:    30/06/2026
 */
@Component
public class AuthTokenFilter extends OncePerRequestFilter {
    @Autowired
    private JwtUtil jwtUtils;

    @Autowired
    private UserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {

        // The Preflight Bypass MUST be the very first line!
        if (request.getMethod().equals("OPTIONS")) {
            filterChain.doFilter(request, response);
            return;
        }

        try {
            // 1. Extract token from HTTP Header
            String jwt = parseJwtFromCookies(request);

            // 2. If token is valid
            if (jwt != null && jwtUtils.validateToken(jwt)) {
                String email = jwtUtils.getEmailFromToken(jwt);
                UserDetails userDetails = userDetailsService.loadUserByUsername(email);

                UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                        userDetails, null, userDetails.getAuthorities());

                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
        } catch (Exception e) {
            logger.error("Cannot authenticate user: " + e.getMessage());
        }

        filterChain.doFilter(request, response);
    }

    // Helper function
    private String parseJwtFromCookies(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();

        // Corrected the null check logic
        if (cookies == null) {
            return null;
        }

        // 1. Extract the separated pieces from the browser's cookies
        String payload = null;
        String signature = null;
        for (Cookie cookie : cookies) {
            if ("payload_cookie".equals(cookie.getName())) {
                payload = cookie.getValue();
            } else if ("signature_cookie".equals(cookie.getName())) {
                signature = cookie.getValue();
            }
        }

        // 2. Stitch them back together
        if (payload != null && signature != null) {
            return payload + "." + signature;
        }
        return null;
    }
}