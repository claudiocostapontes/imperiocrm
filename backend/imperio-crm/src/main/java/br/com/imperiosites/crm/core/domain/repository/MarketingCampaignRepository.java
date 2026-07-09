package br.com.imperiosites.crm.core.domain.repository;

import br.com.imperiosites.crm.core.domain.entity.MarketingCampaign;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MarketingCampaignRepository {
    MarketingCampaign save(MarketingCampaign campaign);
    Optional<MarketingCampaign> findById(UUID id);
    List<MarketingCampaign> findByTenantId(UUID tenantId);
    List<MarketingCampaign> findByTenantIdAndStatus(UUID tenantId, String status);
    void deleteById(UUID id);
}
