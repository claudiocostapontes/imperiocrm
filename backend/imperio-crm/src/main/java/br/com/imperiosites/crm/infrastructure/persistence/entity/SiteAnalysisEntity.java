package br.com.imperiosites.crm.infrastructure.persistence.entity;

import br.com.imperiosites.crm.core.domain.entity.SiteAnalysis;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "site_analyses", indexes = {
    @Index(name = "idx_site_analyses_tenant", columnList = "tenantId")
})
public class SiteAnalysisEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;

    @Column(name = "company_id")
    private UUID companyId;

    @Column(nullable = false, length = 500)
    private String url;

    @Column(name = "visual_score", precision = 5, scale = 2)
    private BigDecimal visualScore;

    @Column(name = "performance_score", precision = 5, scale = 2)
    private BigDecimal performanceScore;

    @Column(name = "seo_score", precision = 5, scale = 2)
    private BigDecimal seoScore;

    @Column(name = "accessibility_score", precision = 5, scale = 2)
    private BigDecimal accessibilityScore;

    @Column(name = "responsiveness_score", precision = 5, scale = 2)
    private BigDecimal responsivenessScore;

    @Column(name = "ssl_valid")
    private Boolean sslValid;

    @Column(name = "technologies_found", columnDefinition = "TEXT")
    private String technologiesFound;

    @Column(name = "cms_detected", length = 100)
    private String cmsDetected;

    @Column(name = "hosting_detected", length = 200)
    private String hostingDetected;

    @Column(columnDefinition = "TEXT")
    private String suggestions;

    @Column(name = "estimated_cost", precision = 15, scale = 2)
    private BigDecimal estimatedCost;

    @Column(name = "analysis_raw", columnDefinition = "JSONB")
    private String analysisRaw;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public SiteAnalysisEntity() {}

    public SiteAnalysisEntity(SiteAnalysis analysis) {
        this.id = analysis.id();
        this.tenantId = analysis.tenantId();
        this.companyId = analysis.companyId();
        this.url = analysis.url();
        this.visualScore = analysis.visualScore();
        this.performanceScore = analysis.performanceScore();
        this.seoScore = analysis.seoScore();
        this.accessibilityScore = analysis.accessibilityScore();
        this.responsivenessScore = analysis.responsivenessScore();
        this.sslValid = analysis.sslValid();
        this.technologiesFound = analysis.technologiesFound();
        this.cmsDetected = analysis.cmsDetected();
        this.hostingDetected = analysis.hostingDetected();
        this.suggestions = analysis.suggestions();
        this.estimatedCost = analysis.estimatedCost();
        this.analysisRaw = analysis.analysisRaw();
    }

    public SiteAnalysis toDomain() {
        return new SiteAnalysis(id, tenantId, companyId, url, visualScore, performanceScore,
                seoScore, accessibilityScore, responsivenessScore, sslValid, technologiesFound,
                cmsDetected, hostingDetected, suggestions, estimatedCost, analysisRaw, createdAt);
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getTenantId() { return tenantId; }
    public void setTenantId(UUID tenantId) { this.tenantId = tenantId; }
    public UUID getCompanyId() { return companyId; }
    public void setCompanyId(UUID companyId) { this.companyId = companyId; }
    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }
    public BigDecimal getVisualScore() { return visualScore; }
    public void setVisualScore(BigDecimal visualScore) { this.visualScore = visualScore; }
    public BigDecimal getPerformanceScore() { return performanceScore; }
    public void setPerformanceScore(BigDecimal performanceScore) { this.performanceScore = performanceScore; }
    public BigDecimal getSeoScore() { return seoScore; }
    public void setSeoScore(BigDecimal seoScore) { this.seoScore = seoScore; }
    public BigDecimal getAccessibilityScore() { return accessibilityScore; }
    public void setAccessibilityScore(BigDecimal accessibilityScore) { this.accessibilityScore = accessibilityScore; }
    public BigDecimal getResponsivenessScore() { return responsivenessScore; }
    public void setResponsivenessScore(BigDecimal responsivenessScore) { this.responsivenessScore = responsivenessScore; }
    public Boolean getSslValid() { return sslValid; }
    public void setSslValid(Boolean sslValid) { this.sslValid = sslValid; }
    public String getTechnologiesFound() { return technologiesFound; }
    public void setTechnologiesFound(String technologiesFound) { this.technologiesFound = technologiesFound; }
    public String getCmsDetected() { return cmsDetected; }
    public void setCmsDetected(String cmsDetected) { this.cmsDetected = cmsDetected; }
    public String getHostingDetected() { return hostingDetected; }
    public void setHostingDetected(String hostingDetected) { this.hostingDetected = hostingDetected; }
    public String getSuggestions() { return suggestions; }
    public void setSuggestions(String suggestions) { this.suggestions = suggestions; }
    public BigDecimal getEstimatedCost() { return estimatedCost; }
    public void setEstimatedCost(BigDecimal estimatedCost) { this.estimatedCost = estimatedCost; }
    public String getAnalysisRaw() { return analysisRaw; }
    public void setAnalysisRaw(String analysisRaw) { this.analysisRaw = analysisRaw; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
