package com.nexus.repository;

import com.nexus.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByGoogleId(String googleId);

    Optional<User> findByEmail(String email);

    /**
     * Update the stored OAuth2 tokens — called by AuthSuccessHandler on each login
     */
    @Modifying
    @Query("""
                UPDATE User u SET
                  u.accessToken   = :accessToken,
                  u.refreshToken  = :refreshToken,
                  u.tokenExpiresAt= :expiresAt,
                  u.updatedAt     = CURRENT_TIMESTAMP
                WHERE u.googleId  = :googleId
            """)
    void updateTokens(String googleId, String accessToken, String refreshToken, LocalDateTime expiresAt);
}
