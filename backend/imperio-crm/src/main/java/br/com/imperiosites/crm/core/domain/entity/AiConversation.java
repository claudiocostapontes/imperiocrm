package br.com.imperiosites.crm.core.domain.entity;

import br.com.imperiosites.crm.shared.enums.AgentType;

import java.time.LocalDateTime;
import java.util.UUID;

public record AiConversation(
        UUID id,
        UUID tenantId,
        UUID userId,
        AgentType agentType,
        String prompt,
        String response,
        Integer tokensUsed,
        String model,
        LocalDateTime createdAt
) {
    public AiConversation {
        if (tenantId == null) throw new IllegalArgumentException("tenantId cannot be null");
        if (agentType == null) throw new IllegalArgumentException("agentType cannot be null");
        if (prompt == null || prompt.isBlank()) throw new IllegalArgumentException("prompt cannot be blank");
        if (response == null || response.isBlank()) throw new IllegalArgumentException("response cannot be blank");
    }
}
