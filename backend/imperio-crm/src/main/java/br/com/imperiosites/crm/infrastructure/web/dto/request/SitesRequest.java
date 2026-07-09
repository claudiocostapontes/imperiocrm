package br.com.imperiosites.crm.infrastructure.web.dto.request;

import br.com.imperiosites.crm.shared.enums.SiteStatus;

import java.time.LocalDateTime;
import java.util.UUID;

public final class SitesRequest {

    private SitesRequest() {}

    public record CreateSiteRequest(
            String domain,
            UUID companyId,
            String hostingProvider,
            String hostingPlan,
            LocalDateTime sslExpiresAt,
            LocalDateTime domainExpiresAt,
            String cmsType,
            String notes
    ) {}

    public record UpdateSiteRequest(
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
            String notes
    ) {}
}
