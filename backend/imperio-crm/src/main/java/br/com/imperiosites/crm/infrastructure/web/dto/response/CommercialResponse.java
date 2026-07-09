package br.com.imperiosites.crm.infrastructure.web.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public final class CommercialResponse {

    private CommercialResponse() {}

    public record SiteAnalysisResponse(
            UUID id,
            String url,
            @JsonProperty("visual_score") BigDecimal visualScore,
            @JsonProperty("performance_score") BigDecimal performanceScore,
            @JsonProperty("seo_score") BigDecimal seoScore,
            @JsonProperty("accessibility_score") BigDecimal accessibilityScore,
            @JsonProperty("responsiveness_score") BigDecimal responsivenessScore,
            @JsonProperty("ssl_valid") Boolean sslValid,
            @JsonProperty("technologies_found") String technologiesFound,
            @JsonProperty("cms_detected") String cmsDetected,
            @JsonProperty("hosting_detected") String hostingDetected,
            String suggestions,
            @JsonProperty("estimated_cost") BigDecimal estimatedCost,
            @JsonProperty("created_at") LocalDateTime createdAt,
            String proposal
    ) {}

    public record AnalysisHistoryResponse(
            UUID id,
            String url,
            @JsonProperty("visual_score") BigDecimal visualScore,
            @JsonProperty("seo_score") BigDecimal seoScore,
            @JsonProperty("performance_score") BigDecimal performanceScore,
            @JsonProperty("created_at") LocalDateTime createdAt
    ) {}
}
