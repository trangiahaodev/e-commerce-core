/*
 * @ (#) AuthController.java    1.0     22/06/2026
 * Copyright (c) 2026 IUH. All rights reserved.
 */

package swe.project.ecommercecore.modules.auth.controller;


/*
 * @description:
 * @authors: Hao, Gia Tran
 * @version:     1.0
 * @created:    22/06/2026
 */

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import swe.project.ecommercecore.modules.account.entity.RefreshToken;
import swe.project.ecommercecore.modules.account.entity.User;
import swe.project.ecommercecore.modules.account.repository.UserRepository;
import swe.project.ecommercecore.modules.account.service.RefreshTokenService;
import swe.project.ecommercecore.modules.account.service.UserService;
import swe.project.ecommercecore.modules.auth.dto.JwtResponseDTO;
import swe.project.ecommercecore.modules.auth.dto.LoginRequestDTO;
import swe.project.ecommercecore.modules.auth.dto.RegisterRequestDTO;
import swe.project.ecommercecore.utils.JwtUtil;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {
    private final UserService userService;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    @Autowired
    private RefreshTokenService refreshTokenService;
    @Autowired
    private UserRepository userRepository;

    public AuthController(UserService userService, AuthenticationManager authenticationManager, JwtUtil jwtUtil) {
        this.userService = userService;
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
    }

    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated() || Objects.equals(authentication.getPrincipal(), "anonymousUser")) {
            return ResponseEntity.status(401).body("No active session");
        }

        // Extract the user details
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();

        // Build the payload to send back to Redux
        Map<String, Object> userInfo = new HashMap<>();
        assert userDetails != null;
        userInfo.put("sub", userDetails.getUsername());

        return ResponseEntity.ok(userInfo);
    }

    @PostMapping("/register")
    public ResponseEntity<String> registerUser(@Valid @RequestBody RegisterRequestDTO registerRequestDTO) {
        try {
            String result = userService.registerUser(registerRequestDTO);
            return ResponseEntity.ok(result); // return 201 Created or 200 OK
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage()); // return 400 Bad request
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> loginUser(@Valid @RequestBody LoginRequestDTO loginRequestDTO) {
        try {
            // 1. Authenticate via Manager
            UsernamePasswordAuthenticationToken unauthenticatedToken =
                    new UsernamePasswordAuthenticationToken(loginRequestDTO.getEmail(), loginRequestDTO.getPassword());
            Authentication authentication = authenticationManager.authenticate(unauthenticatedToken);
            SecurityContextHolder.getContext().setAuthentication(authentication);

            // 2. Extract User Entity to get the ID for the Refresh Token
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            assert userDetails != null;
            User user = userRepository.findUserWithRolesByEmail(userDetails.getUsername());

            // 3. Generate Tokens
            String jwt = jwtUtil.generateToken(user.getEmail());
            RefreshToken refreshToken = refreshTokenService.createRefreshToken(user.getUserId());

            // 4. Split the Access Token (OWASP Standard)
            String[] jwtParts = jwt.split("\\.");
            if (jwtParts.length != 3) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error generating token");
            }
            String payloadPart = jwtParts[0] + "." + jwtParts[1];
            String signaturePart = jwtParts[2];

            // 5. Bake Cookie 1: Payload (Readable by React)
            ResponseCookie payloadCookie = ResponseCookie.from("payload_cookie", payloadPart)
                    .httpOnly(false)
                    .secure(false) // Set to true in production
                    .sameSite("Strict")
                    .path("/")     // Sent on EVERY request
                    .maxAge(60 * 60) // 1 hour
                    .build();

            // 6. Bake Cookie 2: Signature (Locked down)
            ResponseCookie signatureCookie = ResponseCookie.from("signature_cookie", signaturePart)
                    .httpOnly(true)
                    .secure(false)
                    .sameSite("Strict")
                    .path("/")     // Sent on EVERY request
                    .maxAge(60 * 60) // 1 hour
                    .build();

            // 7. Bake Cookie 3: Refresh Token (The Vault)
            ResponseCookie refreshCookie = ResponseCookie.from("refresh_token", refreshToken.getToken())
                    .httpOnly(true)      // Absolute MUST. React should never touch this.
                    .secure(false)
                    .sameSite("Strict")
                    .path("/api/v1/auth/refresh")
                    .maxAge(7 * 24 * 60 * 60)     // 7 days in seconds
                    .build();

            // 8. Dispatch all three cookies to the browser
            return ResponseEntity.ok()
                    .header(HttpHeaders.SET_COOKIE, payloadCookie.toString())
                    .header(HttpHeaders.SET_COOKIE, signatureCookie.toString())
                    .header(HttpHeaders.SET_COOKIE, refreshCookie.toString())
                    .body("Login successful! Security perimeter established.");

        } catch (BadCredentialsException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Error: Invalid email or password");
        }
    }

    @PostMapping("/logout")
    public boolean logoutUser(@Valid String userId) {
        return true;
    }
}
