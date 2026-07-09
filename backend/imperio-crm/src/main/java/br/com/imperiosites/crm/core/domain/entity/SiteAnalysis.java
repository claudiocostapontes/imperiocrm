package br.com.imperiosites.crm.core.domain.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record SiteAnalysis(
        UUID id,
        UUID tenantId,
        UUID companyId,
        String url,
        BigDecimal visualScore,
        BigDecimal performanceScore,
        BigDecimal seoScore,
        BigDecimal accessibilityScore,
        BigDecimal responsivenessScore,
        Boolean sslValid,
        String technologiesFound,
        String cmsDetected,
        String hostingDetected,
        String suggestions,
        BigDecimal estimatedCost,
        String analysisRaw,
        LocalDateTime createdAt
) {
    public SiteAnalysis {
        if (tenantId == null) throw new IllegalArgumentException("tenantId cannot be null");
        if (url == null || url.isBlank()) throw new IllegalArgumentException("url cannot be blank");
    }
}
