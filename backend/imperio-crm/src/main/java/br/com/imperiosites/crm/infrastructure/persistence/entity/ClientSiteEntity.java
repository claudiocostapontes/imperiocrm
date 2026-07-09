package br.com.imperiosites.crm.infrastructure.persistence.entity;

import br.com.imperiosites.crm.core.domain.entity.ClientSite;
import br.com.imperiosites.crm.shared.enums.SiteStatus;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "client_sites", indexes = {
    @Index(name = "idx_client_sites_tenant", columnList = "tenantId"),
    @Index(name = "idx_client_sites_domain", columnList = "domain")
})
public class ClientSiteEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;

    @Column(name = "company_id")
    private UUID companyId;

    @Column(nullable = false, length = 500)
    private String domain;

    @Column(name = "hosting_provider", length = 200)
    private String hostingProvider;

    @Column(name = "hosting_plan", length = 200)
    private String hostingPlan;

    @Column(name = "ssl_expires_at")
    private LocalDateTime sslExpiresAt;

    @Column(name = "domain_expires_at")
    private LocalDateTime domainExpiresAt;

    @Column(name = "backup_enabled")
    private Boolean backupEnabled;

    @Column(name = "monitoring_enabled")
    private Boolean monitoringEnabled;

    @Column(name = "cms_type", length = 100)
    private String cmsType;

    @Column(columnDefinition = "TEXT")
    private String technologies;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private SiteStatus status;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    public ClientSiteEntity() {}

    public ClientSiteEntity(ClientSite site) {
        this.id = site.id();
        this.tenantId = site.tenantId();
        this.companyId = site.companyId();
        this.domain = site.domain();
        this.hostingProvider = site.hostingProvider();
        this.hostingPlan = site.hostingPlan();
        this.sslExpiresAt = site.sslExpiresAt();
        this.domainExpiresAt = site.domainExpiresAt();
        this.backupEnabled = site.backupEnabled();
        this.monitoringEnabled = site.monitoringEnabled();
        this.cmsType = site.cmsType();
        this.technologies = site.technologies();
        this.status = site.status();
        this.notes = site.notes();
    }

    public ClientSite toDomain() {
        return new ClientSite(id, tenantId, companyId, domain, hostingProvider, hostingPlan,
                sslExpiresAt, domainExpiresAt, backupEnabled, monitoringEnabled, cmsType,
                technologies, status, notes, createdAt, updatedAt);
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getTenantId() { return tenantId; }
    public void setTenantId(UUID tenantId) { this.tenantId = tenantId; }
    public UUID getCompanyId() { return companyId; }
    public void setCompanyId(UUID companyId) { this.companyId = companyId; }
    public String getDomain() { return domain; }
    public void setDomain(String domain) { this.domain = domain; }
    public String getHostingProvider() { return hostingProvider; }
    public void setHostingProvider(String hostingProvider) { this.hostingProvider = hostingProvider; }
    public String getHostingPlan() { return hostingPlan; }
    public void setHostingPlan(String hostingPlan) { this.hostingPlan = hostingPlan; }
    public LocalDateTime getSslExpiresAt() { return sslExpiresAt; }
    public void setSslExpiresAt(LocalDateTime sslExpiresAt) { this.sslExpiresAt = sslExpiresAt; }
    public LocalDateTime getDomainExpiresAt() { return domainExpiresAt; }
    public void setDomainExpiresAt(LocalDateTime domainExpiresAt) { this.domainExpiresAt = domainExpiresAt; }
    public Boolean getBackupEnabled() { return backupEnabled; }
    public void setBackupEnabled(Boolean backupEnabled) { this.backupEnabled = backupEnabled; }
    public Boolean getMonitoringEnabled() { return monitoringEnabled; }
    public void setMonitoringEnabled(Boolean monitoringEnabled) { this.monitoringEnabled = monitoringEnabled; }
    public String getCmsType() { return cmsType; }
    public void setCmsType(String cmsType) { this.cmsType = cmsType; }
    public String getTechnologies() { return technologies; }
    public void setTechnologies(String technologies) { this.technologies = technologies; }
    public SiteStatus getStatus() { return status; }
    public void setStatus(SiteStatus status) { this.status = status; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
