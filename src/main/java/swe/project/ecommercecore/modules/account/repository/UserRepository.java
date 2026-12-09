/*
 * @ (#) UserRepository.java    1.0     18/06/2026
 *
 * Copyright (c) 2026 IUH. All rights reserved.
 */

package swe.project.ecommercecore.modules.account.repository;


/*
 * @description:
 * @authors: Hao, Gia Tran
 * @version:     1.0
 * @created:    18/06/2026
 */

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import swe.project.ecommercecore.modules.account.entity.User;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, String> {
    // Register
    boolean existsByEmail(String email);

    // Login
    @Query("SELECT u FROM User u JOIN FETCH u.roles WHERE u.email = :email")
    User findUserWithRolesByEmail(@Param("email") String email);
}
