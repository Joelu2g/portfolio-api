package com.joelsongho.portfolio_api.auth.repository;

import com.joelsongho.portfolio_api.auth.entity.RevokedAuthToken;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RevokedAuthTokenRepository extends JpaRepository<RevokedAuthToken, Long> {

    boolean existsByJti(String jti);
}
