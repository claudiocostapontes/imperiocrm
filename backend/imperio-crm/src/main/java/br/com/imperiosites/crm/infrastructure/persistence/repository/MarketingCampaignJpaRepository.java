package br.com.imperiosites.crm.infrastructure.persistence.repository;

import br.com.imperiosites.crm.infrastructure.persistence.entity.MarketingCampaignEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface MarketingCampaignJpaRepository extends JpaRepository<MarketingCampaignEntity, UUID> {

    List<MarketingCampaignEntity> findByTenantIdOrderByCreatedAtDesc(UUID tenantId);

    List<MarketingCampaignEntity> findByTenantIdAndStatusOrderByCreatedAtDesc(UUID tenantId, String status);
}
