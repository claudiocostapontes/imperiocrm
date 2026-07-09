package br.com.imperiosites.crm.infrastructure.web.dto.response;

import br.com.imperiosites.crm.shared.enums.UserRole;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Set;
import java.util.UUID;

public final class AuthResponse {

    private AuthResponse() {}

    public record AuthResponseDto(
            String accessToken,
            String refreshToken,
            long expiresIn,
            @JsonProperty("token_type") String tokenType
    ) {}

    public record UserResponse(
            UUID id,
            String name,
            String email,
            Set<UserRole> roles,
            UUID tenantId,
            String avatarUrl
    ) {}
}
