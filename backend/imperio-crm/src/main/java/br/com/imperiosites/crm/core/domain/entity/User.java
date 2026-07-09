package br.com.imperiosites.crm.core.domain.entity;

import br.com.imperiosites.crm.shared.enums.UserRole;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;

public record User(
        UUID id,
        UUID tenantId,
        String name,
        String email,
        String passwordHash,
        boolean emailVerified,
        boolean mfaEnabled,
        String mfaSecret,
        String avatarUrl,
        Set<UserRole> roles,
        LocalDateTime lastLoginAt,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        boolean active
) {
    public User {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("name cannot be blank");
        if (email == null || email.isBlank()) throw new IllegalArgumentException("email cannot be blank");
        if (passwordHash == null || passwordHash.isBlank()) throw new IllegalArgumentException("password cannot be blank");
        if (roles == null) roles = Set.of(UserRole.USER);
    }

    public boolean hasRole(UserRole role) {
        return roles.contains(role);
    }

    public boolean hasAnyRole(UserRole... roles) {
        return Set.of(roles).stream().anyMatch(this.roles::contains);
    }
}
