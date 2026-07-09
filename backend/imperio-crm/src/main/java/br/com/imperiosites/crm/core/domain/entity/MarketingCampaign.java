package br.com.imperiosites.crm.core.domain.entity;

import br.com.imperiosites.crm.shared.enums.CampaignStatus;
import br.com.imperiosites.crm.shared.enums.CampaignType;

import java.time.LocalDateTime;
import java.util.UUID;

public record MarketingCampaign(
        UUID id,
        UUID tenantId,
        String name,
        String description,
        CampaignType type,
        CampaignStatus status,
        String subject,
        String senderEmail,
        String senderName,
        UUID templateId,
        LocalDateTime scheduledAt,
        LocalDateTime sentAt,
        Integer totalRecipients,
        Integer successCount,
        Integer openCount,
        Integer clickCount,
        Integer bounceCount,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public MarketingCampaign {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("name cannot be blank");
        if (tenantId == null) throw new IllegalArgumentException("tenantId cannot be null");
        if (type == null) throw new IllegalArgumentException("type cannot be null");
        if (status == null) status = CampaignStatus.DRAFT;
        if (totalRecipients == null) totalRecipients = 0;
        if (successCount == null) successCount = 0;
        if (openCount == null) openCount = 0;
        if (clickCount == null) clickCount = 0;
        if (bounceCount == null) bounceCount = 0;
    }
}
