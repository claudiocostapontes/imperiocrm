package br.com.imperiosites.crm.core.domain.repository;

import br.com.imperiosites.crm.core.domain.entity.SiteAnalysis;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SiteAnalysisRepository {
    SiteAnalysis save(SiteAnalysis analysis);
    Optional<SiteAnalysis> findById(UUID id);
    List<SiteAnalysis> findByTenantId(UUID tenantId);
    List<SiteAnalysis> findByTenantIdAndCompanyId(UUID tenantId, UUID companyId);
    List<SiteAnalysis> findByUrl(String url);
}
