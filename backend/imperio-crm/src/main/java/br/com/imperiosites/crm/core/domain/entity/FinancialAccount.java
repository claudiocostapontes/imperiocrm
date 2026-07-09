package br.com.imperiosites.crm.core.domain.entity;

import br.com.imperiosites.crm.shared.enums.FinancialAccountType;

import java.time.LocalDateTime;
import java.util.UUID;

public record FinancialAccount(
        UUID id,
        UUID tenantId,
        String name,
        FinancialAccountType type,
        String description,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public FinancialAccount {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("name cannot be blank");
        if (type == null) throw new IllegalArgumentException("type cannot be null");
    }
}
