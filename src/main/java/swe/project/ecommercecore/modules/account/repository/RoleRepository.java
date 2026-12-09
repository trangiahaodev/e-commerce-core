/*
* @ (#) RoleRepository.java    1.0     22/06/2026
*
* Copyright (c) 2026 IUH. All rights reserved.
*/ 

package swe.project.ecommercecore.modules.account.repository;


/*
* @description:
* @authors: Hao, Gia Tran
* @version:     1.0
* @created:    22/06/2026
*/

import org.springframework.data.jpa.repository.JpaRepository;
import swe.project.ecommercecore.modules.account.entity.Role;

import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, String> {
    Optional<Role> findByRoleName(String roleName);
}
