package br.com.imperiosites.crm.infrastructure.persistence.repository;

import br.com.imperiosites.crm.core.domain.entity.MarketingCampaign;
import br.com.imperiosites.crm.core.domain.repository.MarketingCampaignRepository;
import br.com.imperiosites.crm.infrastructure.persistence.entity.MarketingCampaignEntity;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class MarketingCampaignRepositoryAdapter implements MarketingCampaignRepository {

    private final MarketingCampaignJpaRepository jpaRepository;

    public MarketingCampaignRepositoryAdapter(MarketingCampaignJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public MarketingCampaign save(MarketingCampaign campaign) {
        return jpaRepository.save(new MarketingCampaignEntity(campaign)).toDomain();
    }

    @Override
    public Optional<MarketingCampaign> findById(UUID id) {
        return jpaRepository.findById(id).map(MarketingCampaignEntity::toDomain);
    }

    @Override
    public List<MarketingCampaign> findByTenantId(UUID tenantId) {
        return jpaRepository.findByTenantIdOrderByCreatedAtDesc(tenantId).stream()
                .map(MarketingCampaignEntity::toDomain)
                .toList();
    }

    @Override
    public List<MarketingCampaign> findByTenantIdAndStatus(UUID tenantId, String status) {
        return jpaRepository.findByTenantIdAndStatusOrderByCreatedAtDesc(tenantId, status).stream()
                .map(MarketingCampaignEntity::toDomain)
                .toList();
    }

    @Override
    public void deleteById(UUID id) {
        jpaRepository.deleteById(id);
    }
}
