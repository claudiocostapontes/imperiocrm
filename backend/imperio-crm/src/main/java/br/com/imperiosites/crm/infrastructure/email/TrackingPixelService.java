package br.com.imperiosites.crm.infrastructure.email;

import br.com.imperiosites.crm.infrastructure.persistence.entity.CampaignRecipientEntity;
import br.com.imperiosites.crm.infrastructure.persistence.repository.CampaignRecipientJpaRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class TrackingPixelService {

    private final CampaignRecipientJpaRepository recipientJpaRepository;

    @Value("${app.base-url:http://localhost:8080}")
    private String baseUrl;

    public TrackingPixelService(CampaignRecipientJpaRepository recipientJpaRepository) {
        this.recipientJpaRepository = recipientJpaRepository;
    }

    public String generateOpenPixel(UUID campaignId, UUID recipientId) {
        return baseUrl + "/api/marketing/track/open/" + campaignId + "/" + recipientId;
    }

    public String generateClickTracker(UUID campaignId, UUID recipientId, String originalUrl) {
        return baseUrl + "/api/marketing/track/click/" + campaignId + "/" + recipientId
                + "?url=" + java.net.URLEncoder.encode(originalUrl, java.nio.charset.StandardCharsets.UTF_8);
    }

    public void trackOpen(UUID campaignId, UUID recipientId) {
        var entity = recipientJpaRepository.findByCampaignIdAndPersonId(campaignId, recipientId);
        if (entity != null && entity.getOpenedAt() == null) {
            entity.setOpenedAt(LocalDateTime.now());
            recipientJpaRepository.save(entity);
        }
    }

    public void trackClick(UUID campaignId, UUID recipientId) {
        var entity = recipientJpaRepository.findByCampaignIdAndPersonId(campaignId, recipientId);
        if (entity != null && entity.getClickedAt() == null) {
            entity.setClickedAt(LocalDateTime.now());
            recipientJpaRepository.save(entity);
        }
    }
}
