package br.com.imperiosites.crm.core.domain.entity;

import br.com.imperiosites.crm.shared.enums.AgentType;

import java.time.LocalDateTime;
import java.util.UUID;

public record AiAgent(
        UUID id,
        UUID tenantId,
        String name,
        AgentType type,
        String systemPrompt,
        String model,
        double temperature,
        int maxTokens,
        boolean active,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public AiAgent {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("name cannot be blank");
        if (tenantId == null) throw new IllegalArgumentException("tenantId cannot be null");
        if (type == null) throw new IllegalArgumentException("type cannot be null");
        if (model == null || model.isBlank()) model = "gpt-4o";
        if (temperature < 0 || temperature > 2) temperature = 0.7;
        if (maxTokens <= 0) maxTokens = 4000;
    }
}
