package br.com.imperiosites.crm.infrastructure.integration.siteanalyzer;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public record SiteAnalysisResult(
        String url,
        String pageTitle,
        String metaDescription,
        boolean hasOgTags,
        String headingStructure,
        boolean sslValid,
        List<String> technologiesFound,
        String cmsDetected,
        String hostingDetected,
        boolean hasResponsiveMeta,
        long pageSizeBytes,
        int externalResourcesCount,
        BigDecimal visualScore,
        BigDecimal performanceScore,
        BigDecimal seoScore,
        BigDecimal accessibilityScore,
        BigDecimal responsivenessScore,
        List<String> suggestions,
        Map<String, Object> rawData
) {
    public String suggestionsAsString() {
        return suggestions != null ? String.join("\n", suggestions) : null;
    }
}
