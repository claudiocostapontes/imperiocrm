package br.com.imperiosites.crm.core.domain.entity;

import java.time.LocalDateTime;
import java.util.UUID;

public record DealActivity(
        UUID id,
        UUID dealId,
        UUID userId,
        String activityType,
        String description,
        String oldValue,
        String newValue,
        LocalDateTime createdAt
) {
    public DealActivity {
        if (dealId == null) throw new IllegalArgumentException("dealId cannot be null");
        if (activityType == null || activityType.isBlank()) throw new IllegalArgumentException("activityType cannot be blank");
    }
}
