/*
 * @ (#) Roles.java    1.0     17/06/2026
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
@ToString(exclude = {"users", "permissions"})
@Builder

@Entity
@Table(name = "roles")
public class Role {
    @Id
    private String roleId;
    private String roleName;

    @ManyToMany(mappedBy = "roles")
    private Set<User> users;

    @ManyToMany
    @JoinTable(name = "role_permission", joinColumns = @JoinColumn(name = "role_id"), inverseJoinColumns = @JoinColumn(name = "permission_id"))
    private Set<Permission> permissions;
}
