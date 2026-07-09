package br.com.imperiosites.crm.core.usecase;

import br.com.imperiosites.crm.core.domain.entity.ClientSite;
import br.com.imperiosites.crm.core.domain.repository.ClientSiteRepository;
import br.com.imperiosites.crm.infrastructure.multitenant.TenantContext;
import br.com.imperiosites.crm.shared.enums.SiteStatus;
import br.com.imperiosites.crm.shared.exception.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@Transactional
public class SitesUseCase {

    private final ClientSiteRepository repository;

    public SitesUseCase(ClientSiteRepository repository) {
        this.repository = repository;
    }

    public ClientSite create(ClientSite site) {
        return repository.save(site);
    }

    public ClientSite update(UUID id, ClientSite updated) {
        var existing = getOrThrow(id);
        var saved = new ClientSite(
                existing.id(), existing.tenantId(), updated.companyId() != null ? updated.companyId() : existing.companyId(),
                updated.domain() != null ? updated.domain() : existing.domain(),
                updated.hostingProvider() != null ? updated.hostingProvider() : existing.hostingProvider(),
                updated.hostingPlan() != null ? updated.hostingPlan() : existing.hostingPlan(),
                updated.sslExpiresAt() != null ? updated.sslExpiresAt() : existing.sslExpiresAt(),
                updated.domainExpiresAt() != null ? updated.domainExpiresAt() : existing.domainExpiresAt(),
                updated.backupEnabled() != null ? updated.backupEnabled() : existing.backupEnabled(),
                updated.monitoringEnabled() != null ? updated.monitoringEnabled() : existing.monitoringEnabled(),
                updated.cmsType() != null ? updated.cmsType() : existing.cmsType(),
                updated.technologies() != null ? updated.technologies() : existing.technologies(),
                updated.status() != null ? updated.status() : existing.status(),
                updated.notes() != null ? updated.notes() : existing.notes(),
                existing.createdAt(), LocalDateTime.now()
        );
        return repository.save(saved);
    }

    @Transactional(readOnly = true)
    public ClientSite getById(UUID id) {
        return getOrThrow(id);
    }

    @Transactional(readOnly = true)
    public List<ClientSite> list(SiteStatus status) {
        var tenantId = getTenantId();
        if (status != null) {
            return repository.findByTenantIdAndStatus(tenantId, status);
        }
        return repository.findByTenantId(tenantId);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getDashboard() {
        var tenantId = getTenantId();
        var total = repository.countByTenantId(tenantId);
        var sslIssues = repository.countByTenantIdWhereSslExpiringSoon(tenantId);
        var domainExpiring = repository.countByTenantIdWhereDomainExpiringSoon(tenantId);

        var byStatus = new LinkedHashMap<String, Long>();
        for (var status : SiteStatus.values()) {
            var count = repository.findByTenantIdAndStatus(tenantId, status).size();
            if (count > 0) byStatus.put(status.name().toLowerCase(), (long) count);
        }

        var healthy = total - sslIssues - domainExpiring;

        var dashboard = new LinkedHashMap<String, Object>();
        dashboard.put("total", total);
        dashboard.put("healthy", Math.max(0, healthy));
        dashboard.put("sslIssues", sslIssues);
        dashboard.put("domainExpiring", domainExpiring);
        dashboard.put("byStatus", byStatus);
        return dashboard;
    }

    @Transactional(readOnly = true)
    public List<ClientSite> getSitesByCompany(UUID companyId) {
        var tenantId = getTenantId();
        return repository.findByTenantIdAndCompanyId(tenantId, companyId);
    }

    public ClientSite checkSslStatus(UUID siteId) {
        var site = getOrThrow(siteId);
        if (site.sslExpiresAt() != null && site.sslExpiresAt().isBefore(LocalDateTime.now())) {
            var updated = new ClientSite(site.id(), site.tenantId(), site.companyId(),
                    site.domain(), site.hostingProvider(), site.hostingPlan(),
                    site.sslExpiresAt(), site.domainExpiresAt(), site.backupEnabled(),
                    site.monitoringEnabled(), site.cmsType(), site.technologies(),
                    SiteStatus.EXPIRED, site.notes(), site.createdAt(), LocalDateTime.now());
            return repository.save(updated);
        }
        return site;
    }

    public ClientSite enableMonitoring(UUID siteId) {
        var site = getOrThrow(siteId);
        var updated = new ClientSite(site.id(), site.tenantId(), site.companyId(),
                site.domain(), site.hostingProvider(), site.hostingPlan(),
                site.sslExpiresAt(), site.domainExpiresAt(), site.backupEnabled(),
                !site.monitoringEnabled(), site.cmsType(), site.technologies(),
                site.status(), site.notes(), site.createdAt(), LocalDateTime.now());
        return repository.save(updated);
    }

    public ClientSite toggleBackup(UUID siteId, boolean enabled) {
        var site = getOrThrow(siteId);
        var updated = new ClientSite(site.id(), site.tenantId(), site.companyId(),
                site.domain(), site.hostingProvider(), site.hostingPlan(),
                site.sslExpiresAt(), site.domainExpiresAt(), enabled,
                site.monitoringEnabled(), site.cmsType(), site.technologies(),
                site.status(), site.notes(), site.createdAt(), LocalDateTime.now());
        return repository.save(updated);
    }

    public void delete(UUID id) {
        getOrThrow(id);
        repository.deleteById(id);
    }

    private ClientSite getOrThrow(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException("ClientSite", id));
    }

    private UUID getTenantId() {
        var tid = TenantContext.getTenantId();
        if (tid == null) throw new NotFoundException("Tenant context not found");
        return UUID.fromString(String.valueOf(tid));
    }
}
