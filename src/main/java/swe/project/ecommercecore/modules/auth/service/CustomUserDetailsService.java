/*
 * @ (#) UserDetailsService.java    1.0     30/06/2026
 * Copyright (c) 2026 IUH. All rights reserved.
 */

package swe.project.ecommercecore.modules.auth.service;


import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import swe.project.ecommercecore.modules.account.entity.User;
import swe.project.ecommercecore.modules.account.repository.UserRepository;

import java.util.ArrayList;
import java.util.Collection;
import java.util.stream.Collectors;

/*
 * @description:
 * @authors: Hao, Gia Tran
 * @version:     1.0
 * @created:    30/06/2026
 */

@Service
public class CustomUserDetailsService implements UserDetailsService {
    private final UserRepository userRepository;

    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    @Transactional
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        // 1. Find user with email in DB
        User user = userRepository.findUserWithRolesByEmail(email);
        if (user == null) {
            throw new UsernameNotFoundException("User Not Found with email: " + email);
        }

        // 2. Cast Role type to GrantedAuthority (Spring Boot's standard)
        // Note: According to SP, Roles should have prefix "ROLE_" before them (ROLE_BUYER)
        Collection<GrantedAuthority> authorities = user.getRoles().stream()
                .map(role -> new SimpleGrantedAuthority("ROLE_" + role.getRoleName()))
                .collect(Collectors.toList());

        // 3. Use built-in User class from Spring Boot
        return new org.springframework.security.core.userdetails.User(
                user.getEmail(),                 // Username (We use email)
                user.getPasswordHashed(),        // Password
                true,                            // isEnabled (Is this account activated?)
                true,                            // accountNonExpired
                true,                            // credentialsNonExpired
                true,                            // accountNonLocked
                authorities
        );
    }
}
