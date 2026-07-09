package br.com.imperiosites.crm.core.domain.entity;

import br.com.imperiosites.crm.shared.enums.ContractStatus;

import java.time.LocalDateTime;
import java.util.UUID;

public record Contract(
        UUID id,
        UUID tenantId,
        UUID proposalId,
        UUID companyId,
        String title,
        String content,
        ContractStatus status,
        Integer version,
        LocalDateTime signedAt,
        String signedBy,
        String signatureData,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public Contract {
        if (tenantId == null) throw new IllegalArgumentException("tenantId cannot be null");
        if (title == null || title.isBlank()) throw new IllegalArgumentException("title cannot be blank");
        if (status == null) status = ContractStatus.DRAFT;
        if (version == null) version = 1;
        if (createdAt == null) createdAt = LocalDateTime.now();
        if (updatedAt == null) updatedAt = LocalDateTime.now();
    }
}
