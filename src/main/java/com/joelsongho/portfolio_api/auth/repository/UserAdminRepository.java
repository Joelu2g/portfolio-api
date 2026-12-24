package com.joelsongho.portfolio_api.auth.repository;

import com.joelsongho.portfolio_api.auth.entity.UserAdmin;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserAdminRepository extends JpaRepository<UserAdmin, Long> {

    Optional<UserAdmin> findByEmail(String email);

    boolean existsByEmail(String email);
}
