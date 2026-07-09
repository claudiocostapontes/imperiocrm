package br.com.imperiosites.crm.core.domain.entity;

import java.time.LocalDateTime;
import java.util.UUID;

public record CampaignRecipient(
        UUID id,
        UUID campaignId,
        UUID personId,
        String email,
        Boolean sent,
        LocalDateTime openedAt,
        LocalDateTime clickedAt,
        Boolean bounced,
        String errorMessage,
        LocalDateTime createdAt
) {
    public CampaignRecipient {
        if (campaignId == null) throw new IllegalArgumentException("campaignId cannot be null");
        if (sent == null) sent = false;
        if (bounced == null) bounced = false;
    }
}
