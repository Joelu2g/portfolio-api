package com.joelsongho.portfolio_api.auth.repository;

import com.joelsongho.portfolio_api.auth.entity.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

    @Query("SELECT rt FROM RefreshToken rt JOIN FETCH rt.userAdmin WHERE rt.tokenHash = :tokenHash")
    Optional<RefreshToken> findByTokenHashWithUser(@Param("tokenHash") String tokenHash);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            UPDATE RefreshToken rt
               SET rt.revoked = true, rt.revokedAt = :revokedAt
             WHERE rt.familyId = :familyId AND rt.revoked = false
            """)
    int revokeAllByFamilyId(@Param("familyId") UUID familyId, @Param("revokedAt") LocalDateTime revokedAt);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            UPDATE RefreshToken rt
               SET rt.revoked = true, rt.revokedAt = :revokedAt
             WHERE rt.userAdmin.id = :userAdminId AND rt.revoked = false
            """)
    int revokeAllActiveByUserAdminId(
            @Param("userAdminId") Long userAdminId,
            @Param("revokedAt") LocalDateTime revokedAt
    );
}
