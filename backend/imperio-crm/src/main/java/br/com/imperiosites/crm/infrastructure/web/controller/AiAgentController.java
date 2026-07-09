package br.com.imperiosites.crm.infrastructure.web.controller;

import br.com.imperiosites.crm.core.usecase.AiAgentUseCase;
import br.com.imperiosites.crm.infrastructure.web.dto.request.AiRequest.CreateAgentRequest;
import br.com.imperiosites.crm.infrastructure.web.dto.request.AiRequest.UpdateAgentRequest;
import br.com.imperiosites.crm.infrastructure.web.dto.response.AiResponse.AgentResponse;
import br.com.imperiosites.crm.infrastructure.web.dto.response.AiResponse.DefaultAgentResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Tag(name = "AI Agents")
@RestController
@RequestMapping("/api/ai/agents")
@PreAuthorize("isAuthenticated()")
public class AiAgentController {

    private final AiAgentUseCase agentUseCase;

    public AiAgentController(AiAgentUseCase agentUseCase) {
        this.agentUseCase = agentUseCase;
    }

    @Operation(summary = "List all AI agents for the current tenant")
    @GetMapping
    public ResponseEntity<List<AgentResponse>> listAll() {
        return ResponseEntity.ok(agentUseCase.getAgents());
    }

    @Operation(summary = "Get an AI agent by id")
    @GetMapping("/{id}")
    public ResponseEntity<AgentResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(agentUseCase.getAgentById(id));
    }

    @Operation(summary = "Create a new AI agent")
    @PostMapping
    public ResponseEntity<AgentResponse> create(@Valid @RequestBody CreateAgentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(agentUseCase.createAgent(request));
    }

    @Operation(summary = "Update an AI agent")
    @PutMapping("/{id}")
    public ResponseEntity<AgentResponse> update(@PathVariable UUID id, @Valid @RequestBody UpdateAgentRequest request) {
        return ResponseEntity.ok(agentUseCase.updateAgent(id, request));
    }

    @Operation(summary = "Delete an AI agent")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        agentUseCase.deleteAgent(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Get default AI agent types")
    @GetMapping("/defaults")
    public ResponseEntity<List<DefaultAgentResponse>> getDefaults() {
        return ResponseEntity.ok(agentUseCase.getDefaultAgents());
    }
}
