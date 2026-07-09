package br.com.imperiosites.crm.core.domain.entity;

import java.time.LocalDateTime;
import java.util.UUID;

public record WhatsAppTemplate(
        UUID id,
        UUID tenantId,
        String name,
        String language,
        String category,
        String bodyContent,
        String headerContent,
        String footerContent,
        String buttonType,
        String waTemplateId,
        TemplateStatus status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public enum TemplateStatus {
        APPROVED, PENDING, REJECTED
    }

    public WhatsAppTemplate {
        if (tenantId == null) throw new IllegalArgumentException("tenantId cannot be null");
        if (name == null || name.isBlank()) throw new IllegalArgumentException("name cannot be blank");
        if (bodyContent == null || bodyContent.isBlank()) throw new IllegalArgumentException("bodyContent cannot be blank");
        if (language == null) language = "pt_BR";
        if (status == null) status = TemplateStatus.PENDING;
    }
}
