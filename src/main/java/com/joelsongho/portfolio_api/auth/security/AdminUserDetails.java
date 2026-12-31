package com.joelsongho.portfolio_api.auth.security;

import com.joelsongho.portfolio_api.auth.entity.UserAdmin;
import com.joelsongho.portfolio_api.auth.enums.Role;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

@Getter
public class AdminUserDetails implements UserDetails {

    private final Long id;
    private final String email;
    private final String passwordHash;
    private final Role role;
    private final LocalDateTime createdAt;
    private final LocalDateTime updatedAt;
    private final Collection<? extends GrantedAuthority> authorities;

    public AdminUserDetails(UserAdmin userAdmin) {
        this.id = userAdmin.getId();
        this.email = userAdmin.getEmail();
        this.passwordHash = userAdmin.getPasswordHash();
        this.role = userAdmin.getRole();
        this.createdAt = userAdmin.getCreatedAt();
        this.updatedAt = userAdmin.getUpdatedAt();
        this.authorities = List.of(new SimpleGrantedAuthority("ROLE_" + userAdmin.getRole().name()));
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return passwordHash;
    }

    @Override
    public String getUsername() {
        return email;
    }
}
