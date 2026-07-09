package br.com.imperiosites.crm.infrastructure.persistence.repository;

import br.com.imperiosites.crm.infrastructure.persistence.entity.CampaignRecipientEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface CampaignRecipientJpaRepository extends JpaRepository<CampaignRecipientEntity, UUID> {

    List<CampaignRecipientEntity> findByCampaignId(UUID campaignId);

    long countByCampaignIdAndSentTrue(UUID campaignId);

    long countByCampaignIdAndOpenedAtIsNotNull(UUID campaignId);

    long countByCampaignIdAndClickedAtIsNotNull(UUID campaignId);

    long countByCampaignIdAndBouncedTrue(UUID campaignId);

    @Query("SELECT cr.email FROM CampaignRecipientEntity cr WHERE cr.campaignId = :campaignId AND cr.sent = true")
    List<String> findEmailsByCampaignIdAndSentTrue(@Param("campaignId") UUID campaignId);

    CampaignRecipientEntity findByCampaignIdAndPersonId(UUID campaignId, UUID personId);
}
