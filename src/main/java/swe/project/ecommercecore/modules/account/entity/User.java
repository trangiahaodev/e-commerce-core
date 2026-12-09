/*
 * @ (#) Users.java    1.0     17/06/2026
 * Copyright (c) 2026 IUH. All rights reserved.
 */

package swe.project.ecommercecore.modules.account.entity;


/*
 * @description:
 * @authors: Hao, Gia Tran
 * @version:     1.0
 * @created:    17/06/2026
 */

import jakarta.persistence.*;
import lombok.*;

import java.util.Set;

@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
@ToString(exclude = {"roles", "userProfile"})
@Builder

@Entity
@Table(name = "users")
public class User {
    // 1. Surrogate key (for communicating with database)
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String userId;

    // 2. Business Key (for communicating with users)
    @Column(unique = true, nullable = false, updatable = false)
    private String userCode;

    private String email;
    private String passwordHashed;

    @Enumerated(EnumType.STRING)
    private AccountStatus accountStatus;

    @JoinTable(name = "user_role", joinColumns = @JoinColumn(name = "user_id"), inverseJoinColumns = @JoinColumn(name = "role_id"))
    @ManyToMany(fetch = FetchType.LAZY)
    private Set<Role> roles;

    @OneToOne(mappedBy = "user")
    private UserProfile userProfile;
}
