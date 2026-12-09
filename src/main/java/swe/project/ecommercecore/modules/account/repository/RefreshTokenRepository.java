/*
 * @ (#) RefreshTokenRepository.java    1.0     01/07/2026
 *
 * Copyright (c) 2026 IUH. All rights reserved.
 */

package swe.project.ecommercecore.modules.account.repository;


/*
 * @description:
 * @authors: Hao, Gia Tran
 * @version:     1.0
 * @created:    01/07/2026
 */

import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import swe.project.ecommercecore.modules.account.entity.RefreshToken;
import swe.project.ecommercecore.modules.account.entity.User;

import java.util.Optional;

@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {
    Optional<RefreshToken> findByToken(String token);

    // Retrieve token when user logs out
    int deleteByUser(User user);

    Optional<RefreshToken> findByUser(User user);
}
