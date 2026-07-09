package br.com.imperiosites.crm.infrastructure.web.dto.request;

import br.com.imperiosites.crm.shared.enums.AgentType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public final class AiRequest {

    private AiRequest() {}

    public record ChatRequest(
            @NotNull AgentType agentType,
            @NotBlank String message
    ) {}

    public record CreateAgentRequest(
            @NotBlank String name,
            @NotNull AgentType type,
            String systemPrompt,
            String model,
            Double temperature,
            Integer maxTokens
    ) {}

    public record UpdateAgentRequest(
            String name,
            String systemPrompt,
            String model,
            Double temperature,
            Integer maxTokens,
            Boolean active
    ) {}
}
