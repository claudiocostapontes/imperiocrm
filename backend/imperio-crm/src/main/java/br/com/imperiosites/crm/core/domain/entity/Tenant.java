package br.com.imperiosites.crm.core.domain.entity;

import br.com.imperiosites.crm.core.domain.valueobject.Document;
import br.com.imperiosites.crm.shared.enums.TenantStatus;

import java.time.LocalDateTime;
import java.util.UUID;

public record Tenant(
        UUID id,
        String name,
        String slug,
        Document document,
        String email,
        String phone,
        TenantStatus status,
        String subscriptionPlan,
        LocalDateTime trialEndsAt,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public Tenant {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("name cannot be blank");
        if (slug == null || slug.isBlank()) throw new IllegalArgumentException("slug cannot be blank");
        if (email == null || email.isBlank()) throw new IllegalArgumentException("email cannot be blank");
        if (status == null) status = TenantStatus.ACTIVE;
    }

    public boolean isTrialExpired() {
        return trialEndsAt != null && LocalDateTime.now().isAfter(trialEndsAt);
    }

    public boolean isActive() {
        return status == TenantStatus.ACTIVE && !isTrialExpired();
    }
}
