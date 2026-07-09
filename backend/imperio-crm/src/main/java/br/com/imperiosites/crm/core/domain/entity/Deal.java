package br.com.imperiosites.crm.core.domain.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public record Deal(
        UUID id,
        UUID tenantId,
        UUID companyId,
        UUID personId,
        UUID pipelineStageId,
        String title,
        String description,
        BigDecimal value,
        String currency,
        Integer probability,
        LocalDate expectedCloseDate,
        LocalDateTime closedAt,
        String lostReason,
        String source,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public Deal {
        if (title == null || title.isBlank()) throw new IllegalArgumentException("title cannot be blank");
        if (tenantId == null) throw new IllegalArgumentException("tenantId cannot be null");
        if (pipelineStageId == null) throw new IllegalArgumentException("pipelineStageId cannot be null");
        if (currency == null || currency.isBlank()) currency = "BRL";
        if (value == null) value = BigDecimal.ZERO;
        if (probability == null) probability = 0;
    }

    public Deal moveToStage(UUID newStageId) {
        return new Deal(id, tenantId, companyId, personId, newStageId, title, description,
                value, currency, probability, expectedCloseDate, closedAt, lostReason, source,
                createdAt, LocalDateTime.now());
    }

    public Deal closeWon() {
        return new Deal(id, tenantId, companyId, personId, pipelineStageId, title, description,
                value, currency, 100, expectedCloseDate, LocalDateTime.now(), null, source,
                createdAt, LocalDateTime.now());
    }

    public Deal closeLost(String reason) {
        return new Deal(id, tenantId, companyId, personId, pipelineStageId, title, description,
                value, currency, 0, expectedCloseDate, LocalDateTime.now(), reason, source,
                createdAt, LocalDateTime.now());
    }
}
