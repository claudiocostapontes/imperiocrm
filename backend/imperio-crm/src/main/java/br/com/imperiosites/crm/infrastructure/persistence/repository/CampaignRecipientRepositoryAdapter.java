package br.com.imperiosites.crm.infrastructure.persistence.repository;

import br.com.imperiosites.crm.core.domain.entity.CampaignRecipient;
import br.com.imperiosites.crm.core.domain.repository.CampaignRecipientRepository;
import br.com.imperiosites.crm.infrastructure.persistence.entity.CampaignRecipientEntity;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class CampaignRecipientRepositoryAdapter implements CampaignRecipientRepository {

    private final CampaignRecipientJpaRepository jpaRepository;

    public CampaignRecipientRepositoryAdapter(CampaignRecipientJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public CampaignRecipient save(CampaignRecipient recipient) {
        return jpaRepository.save(new CampaignRecipientEntity(recipient)).toDomain();
    }

    @Override
    public List<CampaignRecipient> saveAll(List<CampaignRecipient> recipients) {
        return jpaRepository.saveAll(recipients.stream()
                .map(CampaignRecipientEntity::new)
                .toList()).stream()
                .map(CampaignRecipientEntity::toDomain)
                .toList();
    }

    @Override
    public Optional<CampaignRecipient> findById(UUID id) {
        return jpaRepository.findById(id).map(CampaignRecipientEntity::toDomain);
    }

    @Override
    public List<CampaignRecipient> findByCampaignId(UUID campaignId) {
        return jpaRepository.findByCampaignId(campaignId).stream()
                .map(CampaignRecipientEntity::toDomain)
                .toList();
    }

    @Override
    public long countByCampaignIdAndSentTrue(UUID campaignId) {
        return jpaRepository.countByCampaignIdAndSentTrue(campaignId);
    }

    @Override
    public long countByCampaignIdAndOpenedAtIsNotNull(UUID campaignId) {
        return jpaRepository.countByCampaignIdAndOpenedAtIsNotNull(campaignId);
    }

    @Override
    public long countByCampaignIdAndClickedAtIsNotNull(UUID campaignId) {
        return jpaRepository.countByCampaignIdAndClickedAtIsNotNull(campaignId);
    }

    @Override
    public long countByCampaignIdAndBouncedTrue(UUID campaignId) {
        return jpaRepository.countByCampaignIdAndBouncedTrue(campaignId);
    }
}
