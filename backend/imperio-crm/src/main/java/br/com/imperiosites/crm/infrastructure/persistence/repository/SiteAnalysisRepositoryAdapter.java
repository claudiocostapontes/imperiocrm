package br.com.imperiosites.crm.infrastructure.persistence.repository;

import br.com.imperiosites.crm.core.domain.entity.SiteAnalysis;
import br.com.imperiosites.crm.core.domain.repository.SiteAnalysisRepository;
import br.com.imperiosites.crm.infrastructure.persistence.entity.SiteAnalysisEntity;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class SiteAnalysisRepositoryAdapter implements SiteAnalysisRepository {

    private final SiteAnalysisJpaRepository jpaRepository;

    public SiteAnalysisRepositoryAdapter(SiteAnalysisJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public SiteAnalysis save(SiteAnalysis analysis) {
        return jpaRepository.save(new SiteAnalysisEntity(analysis)).toDomain();
    }

    @Override
    public Optional<SiteAnalysis> findById(UUID id) {
        return jpaRepository.findById(id).map(SiteAnalysisEntity::toDomain);
    }

    @Override
    public List<SiteAnalysis> findByTenantId(UUID tenantId) {
        return jpaRepository.findByTenantIdOrderByCreatedAtDesc(tenantId).stream()
                .map(SiteAnalysisEntity::toDomain)
                .toList();
    }

    @Override
    public List<SiteAnalysis> findByTenantIdAndCompanyId(UUID tenantId, UUID companyId) {
        return jpaRepository.findByTenantIdAndCompanyIdOrderByCreatedAtDesc(tenantId, companyId).stream()
                .map(SiteAnalysisEntity::toDomain)
                .toList();
    }

    @Override
    public List<SiteAnalysis> findByUrl(String url) {
        return jpaRepository.findByUrl(url).stream()
                .map(SiteAnalysisEntity::toDomain)
                .toList();
    }
}
