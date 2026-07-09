package br.com.imperiosites.crm.infrastructure.persistence.repository;

import br.com.imperiosites.crm.infrastructure.persistence.entity.SiteAnalysisEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface SiteAnalysisJpaRepository extends JpaRepository<SiteAnalysisEntity, UUID> {
    List<SiteAnalysisEntity> findByTenantIdOrderByCreatedAtDesc(UUID tenantId);
    List<SiteAnalysisEntity> findByTenantIdAndCompanyIdOrderByCreatedAtDesc(UUID tenantId, UUID companyId);
    List<SiteAnalysisEntity> findByUrl(String url);
}
