package br.com.imperiosites.crm.infrastructure.web.dto.response;

import br.com.imperiosites.crm.shared.enums.AgentType;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDateTime;
import java.util.UUID;

public final class AiResponse {

    private AiResponse() {}

    public record ChatResponse(
            String response,
            AgentType agentType,
            @JsonProperty("tokens_used") Integer tokensUsed,
            String model,
            LocalDateTime timestamp
    ) {}

    public record AgentResponse(
            UUID id,
            String name,
            AgentType type,
            @JsonProperty("system_prompt") String systemPrompt,
            String model,
            double temperature,
            @JsonProperty("max_tokens") int maxTokens,
            boolean active,
            LocalDateTime createdAt
    ) {}

    public record ConversationStats(
            long totalConversations
    ) {}

    public record DefaultAgentResponse(
            AgentType type,
            String displayName,
            String description,
            String defaultPrompt
    ) {}
}
