package br.com.imperiosites.crm.infrastructure.web.dto.request;

import br.com.imperiosites.crm.shared.enums.CompanyStatus;
import br.com.imperiosites.crm.shared.enums.PersonStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public final class MarketingRequest {

    private MarketingRequest() {}

    public record CreateCampaignRequest(
            @NotBlank String name,
            String description,
            @NotNull br.com.imperiosites.crm.shared.enums.CampaignType type,
            String subject,
            String senderEmail,
            String senderName,
            UUID templateId,
            LocalDateTime scheduledAt,
            List<UUID> personIds,
            List<UUID> companyIds
    ) {}

    public record UpdateCampaignRequest(
            String name,
            String description,
            br.com.imperiosites.crm.shared.enums.CampaignType type,
            String subject,
            String senderEmail,
            String senderName,
            UUID templateId,
            LocalDateTime scheduledAt
    ) {}

    public record CreateTemplateRequest(
            @NotBlank String name,
            String description,
            @NotBlank String subject,
            String bodyHtml,
            String category,
            List<String> variables
    ) {}

    public record UpdateTemplateRequest(
            String name,
            String description,
            String subject,
            String bodyHtml,
            String category,
            List<String> variables
    ) {}

    public record SegmentRequest(
            List<String> tags,
            String city,
            String state,
            CompanyStatus companyStatus,
            PersonStatus personStatus,
            LocalDate createdAfter,
            LocalDate createdBefore
    ) {}
}
