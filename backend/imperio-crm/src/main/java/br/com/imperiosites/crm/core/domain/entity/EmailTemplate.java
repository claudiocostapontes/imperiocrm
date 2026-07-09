package br.com.imperiosites.crm.core.domain.entity;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record EmailTemplate(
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
    public EmailTemplate {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("name cannot be blank");
        if (tenantId == null) throw new IllegalArgumentException("tenantId cannot be null");
        if (subject == null || subject.isBlank()) throw new IllegalArgumentException("subject cannot be blank");
        if (variables == null) variables = List.of();
    }
}
