/*
 * @ (#) Permission.java    1.0     17/06/2026
 * Copyright (c) 2026 IUH. All rights reserved.
 */

package swe.project.ecommercecore.modules.account.entity;


import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import lombok.*;

import java.util.List;

/*
 * @description:
 * @authors: Hao, Gia Tran
 * @version:     1.0
 * @created:    17/06/2026
 */

@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
@ToString(exclude = {"roles"})
@Builder

@Entity
@Table(name = "permissions")
public class Permission {
    @Id
    private String permissionId;
    private String permissionName;

    @ManyToMany(mappedBy = "permissions")
    private List<Role> roles;
}
