package br.com.imperiosites.crm.core.domain.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record PipelineStage(
        UUID id,
        UUID tenantId,
        String name,
        String description,
        Integer stageOrder,
        String color,
        BigDecimal probability,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public PipelineStage {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("name cannot be blank");
        if (tenantId == null) throw new IllegalArgumentException("tenantId cannot be null");
        if (stageOrder == null) stageOrder = 0;
        if (color == null || color.isBlank()) color = "#6B7280";
        if (probability == null) probability = BigDecimal.ZERO;
    }
}
