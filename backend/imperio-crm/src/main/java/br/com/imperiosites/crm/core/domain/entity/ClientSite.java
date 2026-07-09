package br.com.imperiosites.crm.core.domain.entity;

import br.com.imperiosites.crm.shared.enums.SiteStatus;

import java.time.LocalDateTime;
import java.util.UUID;

public record ClientSite(
        UUID id,
        UUID tenantId,
        UUID companyId,
        String domain,
        String hostingProvider,
        String hostingPlan,
        LocalDateTime sslExpiresAt,
        LocalDateTime domainExpiresAt,
        Boolean backupEnabled,
        Boolean monitoringEnabled,
        String cmsType,
        String technologies,
        SiteStatus status,
        String notes,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public ClientSite {
        if (tenantId == null) throw new IllegalArgumentException("tenantId cannot be null");
        if (domain == null || domain.isBlank()) throw new IllegalArgumentException("domain cannot be blank");
        if (status == null) status = SiteStatus.ACTIVE;
        if (backupEnabled == null) backupEnabled = false;
        if (monitoringEnabled == null) monitoringEnabled = false;
    }

    public boolean isSslExpired() {
        return sslExpiresAt != null && sslExpiresAt.isBefore(LocalDateTime.now());
    }

    public boolean isDomainExpired() {
        return domainExpiresAt != null && domainExpiresAt.isBefore(LocalDateTime.now());
    }

    public boolean needsRenewal() {
        var threshold = LocalDateTime.now().plusDays(30);
        return (sslExpiresAt != null && sslExpiresAt.isBefore(threshold))
                || (domainExpiresAt != null && domainExpiresAt.isBefore(threshold));
    }
}
