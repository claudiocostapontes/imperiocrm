package br.com.imperiosites.crm.core.domain.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record ProposalItem(
        UUID id,
        UUID proposalId,
        String description,
        BigDecimal quantity,
        BigDecimal unitPrice,
        BigDecimal total,
        LocalDateTime createdAt
) {
    public ProposalItem {
        if (description == null || description.isBlank())
            throw new IllegalArgumentException("description cannot be blank");
        if (quantity == null || quantity.compareTo(BigDecimal.ZERO) <= 0)
            throw new IllegalArgumentException("quantity must be positive");
        if (unitPrice == null || unitPrice.compareTo(BigDecimal.ZERO) < 0)
            throw new IllegalArgumentException("unitPrice cannot be negative");
        if (total == null) total = quantity.multiply(unitPrice);
        if (createdAt == null) createdAt = LocalDateTime.now();
    }
}
