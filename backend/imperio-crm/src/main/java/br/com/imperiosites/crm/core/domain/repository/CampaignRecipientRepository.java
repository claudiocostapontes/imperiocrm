package br.com.imperiosites.crm.core.domain.repository;

import br.com.imperiosites.crm.core.domain.entity.CampaignRecipient;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CampaignRecipientRepository {
    CampaignRecipient save(CampaignRecipient recipient);
    List<CampaignRecipient> saveAll(List<CampaignRecipient> recipients);
    Optional<CampaignRecipient> findById(UUID id);
    List<CampaignRecipient> findByCampaignId(UUID campaignId);
    long countByCampaignIdAndSentTrue(UUID campaignId);
    long countByCampaignIdAndOpenedAtIsNotNull(UUID campaignId);
    long countByCampaignIdAndClickedAtIsNotNull(UUID campaignId);
    long countByCampaignIdAndBouncedTrue(UUID campaignId);
}
