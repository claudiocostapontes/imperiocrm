package br.com.imperiosites.crm.infrastructure.web.controller;

import br.com.imperiosites.crm.core.usecase.AiChatUseCase;
import br.com.imperiosites.crm.infrastructure.web.dto.request.AiRequest.ChatRequest;
import br.com.imperiosites.crm.infrastructure.web.dto.response.AiResponse.ChatResponse;
import br.com.imperiosites.crm.infrastructure.web.dto.response.AiResponse.ConversationStats;
import br.com.imperiosites.crm.shared.enums.AgentType;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "AI Chat")
@RestController
@RequestMapping("/api/ai/chat")
@PreAuthorize("isAuthenticated()")
public class AiChatController {

    private final AiChatUseCase chatUseCase;

    public AiChatController(AiChatUseCase chatUseCase) {
        this.chatUseCase = chatUseCase;
    }

    @Operation(summary = "Send a message to an AI agent")
    @PostMapping
    public ResponseEntity<ChatResponse> chat(@Valid @RequestBody ChatRequest request) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(chatUseCase.chat(request));
    }

    @Operation(summary = "Get conversation history")
    @GetMapping("/history")
    public ResponseEntity<List<ChatResponse>> getHistory(
            @RequestParam(required = false) AgentType agentType,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(chatUseCase.getHistory(agentType, PageRequest.of(page, size)));
    }

    @Operation(summary = "Get conversation stats")
    @GetMapping("/stats")
    public ResponseEntity<ConversationStats> getStats() {
        return ResponseEntity.ok(chatUseCase.getConversationStats());
    }
}
