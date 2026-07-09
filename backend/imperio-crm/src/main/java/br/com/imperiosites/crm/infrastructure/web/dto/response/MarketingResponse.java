package br.com.imperiosites.crm.infrastructure.web.dto.response;

import br.com.imperiosites.crm.core.domain.entity.EmailTemplate;
import br.com.imperiosites.crm.core.domain.entity.MarketingCampaign;
import br.com.imperiosites.crm.shared.enums.CampaignStatus;
import br.com.imperiosites.crm.shared.enums.CampaignType;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public final class MarketingResponse {

    private MarketingResponse() {}

    public record CampaignResponse(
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
        public static CampaignResponse from(MarketingCampaign c) {
            return new CampaignResponse(
                    c.id(), c.tenantId(), c.name(), c.description(), c.type(), c.status(),
                    c.subject(), c.senderEmail(), c.senderName(), c.templateId(),
                    c.scheduledAt(), c.sentAt(), c.totalRecipients(), c.successCount(),
                    c.openCount(), c.clickCount(), c.bounceCount(), c.createdAt(), c.updatedAt());
        }
    }

    public record CampaignStatsResponse(
            long total,
            long sent,
            long opened,
            long clicked,
            long bounced,
            double openRate,
            double clickRate
    ) {}

    public record TemplateResponse(
            UUID id,
            UUID tenantId,
            String name,
            String description,
            String subject,
            String bodyHtml,
            String bodyText,
            String category,
            List<String> variables,
            LocalDateTime createdAt,
            LocalDateTime updatedAt
    ) {
        public static TemplateResponse from(EmailTemplate t) {
            return new TemplateResponse(
                    t.id(), t.tenantId(), t.name(), t.description(), t.subject(),
                    t.bodyHtml(), t.bodyText(), t.category(), t.variables(),
                    t.createdAt(), t.updatedAt());
        }
    }

    public record ImportResponse(
            int totalRows,
            int importedCount,
            int skippedCount,
            List<String> errors
    ) {}
}
