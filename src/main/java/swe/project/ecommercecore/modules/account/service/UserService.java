/*
* @ (#) UserService.java    1.0     18/06/2026
* Copyright (c) 2026 IUH. All rights reserved.
*/ 

package swe.project.ecommercecore.modules.account.service;


/*
* @description:
* @authors: Hao, Gia Tran
* @version:     1.0
* @created:    18/06/2026
*/

import jakarta.transaction.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import swe.project.ecommercecore.modules.account.entity.AccountStatus;
import swe.project.ecommercecore.modules.account.entity.Role;
import swe.project.ecommercecore.modules.account.entity.User;
import swe.project.ecommercecore.modules.account.entity.UserProfile;
import swe.project.ecommercecore.modules.account.repository.RoleRepository;
import swe.project.ecommercecore.modules.account.repository.UserProfileRepository;
import swe.project.ecommercecore.modules.account.repository.UserRepository;
import swe.project.ecommercecore.modules.auth.dto.RegisterRequestDTO;
import swe.project.ecommercecore.utils.UserCodeGeneratorService;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final RoleRepository roleRepository;
    private final UserProfileRepository userProfileRepository;
    private final UserCodeGeneratorService userCodeGeneratorService;

    // Constructor Injection
    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder, RoleRepository roleRepository, UserProfileRepository userProfileRepository, UserCodeGeneratorService userCodeGeneratorService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.roleRepository = roleRepository;
        this.userProfileRepository = userProfileRepository;
        this.userCodeGeneratorService = userCodeGeneratorService;
    }

    @Transactional
    public String registerUser(RegisterRequestDTO registerRequestDTO) {
        // 1. Check if exists
        if (userRepository.existsByEmail(registerRequestDTO.getEmail())) {
            throw new IllegalArgumentException("Email already exists in the system!");
        }

        // 2. Mapping DTO --> Entity
        User newUser = new User();
        newUser.setUserCode(userCodeGeneratorService.generateUserCode());
        newUser.setEmail(registerRequestDTO.getEmail());
        newUser.setPasswordHashed(passwordEncoder.encode(registerRequestDTO.getPassword()));
        newUser.setAccountStatus(AccountStatus.ACTIVE);

        Role buyerRole = roleRepository.findByRoleName("BUYER").orElseThrow(() -> new RuntimeException("Role Buyer not found!"));
        newUser.setRoles(Set.of(buyerRole));

        UserProfile profile = new UserProfile();
        profile.setUser(newUser);
        profile.setFullName(registerRequestDTO.getFullName());
        profile.setPhoneNumbers(List.of(registerRequestDTO.getPhone()));

        // 3. Save into DB
        userRepository.save(newUser);
        userProfileRepository.save(profile);

        return "User registered successfully";
    }
}



















