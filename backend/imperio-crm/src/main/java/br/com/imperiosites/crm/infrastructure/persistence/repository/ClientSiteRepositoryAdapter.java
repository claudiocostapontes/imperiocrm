package br.com.imperiosites.crm.infrastructure.persistence.repository;

import br.com.imperiosites.crm.core.domain.entity.ClientSite;
import br.com.imperiosites.crm.core.domain.repository.ClientSiteRepository;
import br.com.imperiosites.crm.infrastructure.persistence.entity.ClientSiteEntity;
import br.com.imperiosites.crm.shared.enums.SiteStatus;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class ClientSiteRepositoryAdapter implements ClientSiteRepository {

    private final ClientSiteJpaRepository jpaRepository;

    public ClientSiteRepositoryAdapter(ClientSiteJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public ClientSite save(ClientSite site) {
        return jpaRepository.save(new ClientSiteEntity(site)).toDomain();
    }

    @Override
    public Optional<ClientSite> findById(UUID id) {
        return jpaRepository.findById(id).map(ClientSiteEntity::toDomain);
    }

    @Override
    public List<ClientSite> findByTenantId(UUID tenantId) {
        return jpaRepository.findByTenantIdOrderByCreatedAtDesc(tenantId).stream()
                .map(ClientSiteEntity::toDomain)
                .toList();
    }

    @Override
    public List<ClientSite> findByTenantIdAndStatus(UUID tenantId, SiteStatus status) {
        return jpaRepository.findByTenantIdAndStatusOrderByCreatedAtDesc(tenantId, status).stream()
                .map(ClientSiteEntity::toDomain)
                .toList();
    }

    @Override
    public Optional<ClientSite> findByDomain(String domain) {
        return jpaRepository.findByDomain(domain).map(ClientSiteEntity::toDomain);
    }

    @Override
    public long countByTenantId(UUID tenantId) {
        return jpaRepository.countByTenantId(tenantId);
    }

    @Override
    public long countByTenantIdWhereSslExpiringSoon(UUID tenantId) {
        var now = LocalDateTime.now();
        var threshold = now.plusDays(30);
        return jpaRepository.countByTenantIdWhereSslExpiringSoon(tenantId, now, threshold);
    }

    @Override
    public long countByTenantIdWhereDomainExpiringSoon(UUID tenantId) {
        var now = LocalDateTime.now();
        var threshold = now.plusDays(30);
        return jpaRepository.countByTenantIdWhereDomainExpiringSoon(tenantId, now, threshold);
    }

    @Override
    public void deleteById(UUID id) {
        jpaRepository.deleteById(id);
    }

    @Override
    public List<ClientSite> findByTenantIdAndCompanyId(UUID tenantId, UUID companyId) {
        return jpaRepository.findByTenantIdAndCompanyIdOrderByCreatedAtDesc(tenantId, companyId).stream()
                .map(ClientSiteEntity::toDomain)
                .toList();
    }
}
