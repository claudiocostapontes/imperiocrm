package br.com.imperiosites.crm.core.usecase;

import br.com.imperiosites.crm.core.domain.entity.AiAgent;
import br.com.imperiosites.crm.core.domain.repository.AiAgentRepository;
import br.com.imperiosites.crm.infrastructure.ai.AgentPromptFactory;
import br.com.imperiosites.crm.infrastructure.multitenant.TenantContext;
import br.com.imperiosites.crm.infrastructure.web.dto.request.AiRequest.CreateAgentRequest;
import br.com.imperiosites.crm.infrastructure.web.dto.request.AiRequest.UpdateAgentRequest;
import br.com.imperiosites.crm.infrastructure.web.dto.response.AiResponse.AgentResponse;
import br.com.imperiosites.crm.infrastructure.web.dto.response.AiResponse.DefaultAgentResponse;
import br.com.imperiosites.crm.shared.enums.AgentType;
import br.com.imperiosites.crm.shared.exception.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class AiAgentUseCase {

    private final AiAgentRepository agentRepository;
    private final AgentPromptFactory promptFactory;

    public AiAgentUseCase(AiAgentRepository agentRepository, AgentPromptFactory promptFactory) {
        this.agentRepository = agentRepository;
        this.promptFactory = promptFactory;
    }

    public List<AgentResponse> getAgents() {
        var tenantId = getTenantId();
        return agentRepository.findByTenantId(tenantId).stream()
                .map(this::toAgentResponse)
                .toList();
    }

    public AgentResponse getAgentById(UUID id) {
        var agent = agentRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("AiAgent", id));
        return toAgentResponse(agent);
    }

    public AgentResponse createAgent(CreateAgentRequest request) {
        var tenantId = getTenantId();

        var agent = new AiAgent(
                UUID.randomUUID(),
                tenantId,
                request.name(),
                request.type(),
                request.systemPrompt() != null ? request.systemPrompt() : promptFactory.getSystemPrompt(request.type()),
                request.model() != null ? request.model() : "gpt-4o",
                request.temperature() != null ? request.temperature() : 0.7,
                request.maxTokens() != null ? request.maxTokens() : 4000,
                true,
                LocalDateTime.now(),
                LocalDateTime.now()
        );

        return toAgentResponse(agentRepository.save(agent));
    }

    public AgentResponse updateAgent(UUID id, UpdateAgentRequest request) {
        var existing = agentRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("AiAgent", id));

        var updated = new AiAgent(
                existing.id(),
                existing.tenantId(),
                request.name() != null ? request.name() : existing.name(),
                existing.type(),
                request.systemPrompt() != null ? request.systemPrompt() : existing.systemPrompt(),
                request.model() != null ? request.model() : existing.model(),
                request.temperature() != null ? request.temperature() : existing.temperature(),
                request.maxTokens() != null ? request.maxTokens() : existing.maxTokens(),
                request.active() != null ? request.active() : existing.active(),
                existing.createdAt(),
                LocalDateTime.now()
        );

        return toAgentResponse(agentRepository.save(updated));
    }

    public void deleteAgent(UUID id) {
        var agent = agentRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("AiAgent", id));
        agentRepository.deleteById(id);
    }

    public List<DefaultAgentResponse> getDefaultAgents() {
        return Arrays.stream(AgentType.values())
                .map(type -> new DefaultAgentResponse(
                        type,
                        type.getDisplayName(),
                        type.getDescription(),
                        promptFactory.getSystemPrompt(type)
                ))
                .toList();
    }

    private AgentResponse toAgentResponse(AiAgent agent) {
        return new AgentResponse(
                agent.id(),
                agent.name(),
                agent.type(),
                agent.systemPrompt(),
                agent.model(),
                agent.temperature(),
                agent.maxTokens(),
                agent.active(),
                agent.createdAt()
        );
    }

    private UUID getTenantId() {
        var tid = TenantContext.getTenantId();
        if (tid == null) throw new NotFoundException("Tenant context not found");
        return UUID.fromString(String.valueOf(tid));
    }
}
