package br.com.imperiosites.crm.infrastructure.web.dto.response;

import br.com.imperiosites.crm.core.domain.entity.ClientSite;
import br.com.imperiosites.crm.shared.enums.SiteStatus;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

public final class SitesResponse {

    private SitesResponse() {}

    public record SiteResponse(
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
        public static SiteResponse from(ClientSite s) {
            return new SiteResponse(
                    s.id(), s.tenantId(), s.companyId(), s.domain(),
                    s.hostingProvider(), s.hostingPlan(), s.sslExpiresAt(),
                    s.domainExpiresAt(), s.backupEnabled(), s.monitoringEnabled(),
                    s.cmsType(), s.technologies(), s.status(), s.notes(),
                    s.createdAt(), s.updatedAt());
        }
    }

    public record SitesDashboardResponse(
            long total,
            long healthy,
            long sslIssues,
            long domainExpiring,
            Map<String, Long> byStatus
    ) {
        @SuppressWarnings("unchecked")
        public static SitesDashboardResponse from(Map<String, Object> dashboard) {
            return new SitesDashboardResponse(
                    ((Number) dashboard.get("total")).longValue(),
                    ((Number) dashboard.get("healthy")).longValue(),
                    ((Number) dashboard.get("sslIssues")).longValue(),
                    ((Number) dashboard.get("domainExpiring")).longValue(),
                    (Map<String, Long>) dashboard.get("byStatus")
            );
        }
    }
}
