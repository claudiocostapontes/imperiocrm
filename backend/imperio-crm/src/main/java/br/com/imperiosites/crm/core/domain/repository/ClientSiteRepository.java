package br.com.imperiosites.crm.core.domain.repository;

import br.com.imperiosites.crm.core.domain.entity.ClientSite;
import br.com.imperiosites.crm.shared.enums.SiteStatus;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ClientSiteRepository {
    ClientSite save(ClientSite site);
    Optional<ClientSite> findById(UUID id);
    List<ClientSite> findByTenantId(UUID tenantId);
    List<ClientSite> findByTenantIdAndStatus(UUID tenantId, SiteStatus status);
    Optional<ClientSite> findByDomain(String domain);
    long countByTenantId(UUID tenantId);
    long countByTenantIdWhereSslExpiringSoon(UUID tenantId);
    long countByTenantIdWhereDomainExpiringSoon(UUID tenantId);
    void deleteById(UUID id);
    List<ClientSite> findByTenantIdAndCompanyId(UUID tenantId, UUID companyId);
}
