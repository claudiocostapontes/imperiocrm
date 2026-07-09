package br.com.imperiosites.crm.infrastructure.web.controller;

import br.com.imperiosites.crm.core.usecase.WhatsAppUseCase;
import br.com.imperiosites.crm.infrastructure.integration.whatsapp.dto.WebhookPayload;
import br.com.imperiosites.crm.infrastructure.web.dto.request.WhatsAppRequest.CreateTemplateRequest;
import br.com.imperiosites.crm.infrastructure.web.dto.request.WhatsAppRequest.SendMessageRequest;
import br.com.imperiosites.crm.infrastructure.web.dto.response.WhatsAppResponse.WhatsAppConversationResponse;
import br.com.imperiosites.crm.infrastructure.web.dto.response.WhatsAppResponse.WhatsAppMessageResponse;
import br.com.imperiosites.crm.infrastructure.web.dto.response.WhatsAppResponse.WhatsAppTemplateResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Tag(name = "WhatsApp")
@RestController
@RequestMapping("/api/whatsapp")
public class WhatsAppController {

    private final WhatsAppUseCase whatsAppUseCase;

    public WhatsAppController(WhatsAppUseCase whatsAppUseCase) {
        this.whatsAppUseCase = whatsAppUseCase;
    }

    @Operation(summary = "Send a WhatsApp message")
    @PostMapping("/send")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<WhatsAppMessageResponse> send(@Valid @RequestBody SendMessageRequest request) {
        var message = whatsAppUseCase.sendMessage(request);
        return ResponseEntity.status(HttpStatus.OK).body(toMessageResponse(message));
    }

    @Operation(summary = "List WhatsApp conversations")
    @GetMapping("/conversations")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<WhatsAppConversationResponse>> getConversations() {
        var conversations = whatsAppUseCase.getConversations().stream()
                .map(this::toConversationResponse)
                .toList();
        return ResponseEntity.ok(conversations);
    }

    @Operation(summary = "Get messages from a conversation")
    @GetMapping("/conversations/{id}/messages")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<WhatsAppMessageResponse>> getMessages(@PathVariable UUID id) {
        var messages = whatsAppUseCase.getMessages(id).stream()
                .map(this::toMessageResponse)
                .toList();
        return ResponseEntity.ok(messages);
    }

    @Operation(summary = "Archive a conversation")
    @PostMapping("/conversations/{id}/archive")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Void> archiveConversation(@PathVariable UUID id) {
        whatsAppUseCase.archiveConversation(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Get unread conversation count")
    @GetMapping("/conversations/unread-count")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Map<String, Long>> getUnreadCount() {
        var count = whatsAppUseCase.getUnreadCount();
        return ResponseEntity.ok(Map.of("unread_count", count));
    }

    @Operation(summary = "Create a WhatsApp template")
    @PostMapping("/templates")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<WhatsAppTemplateResponse> createTemplate(@Valid @RequestBody CreateTemplateRequest request) {
        var template = whatsAppUseCase.createTemplate(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(toTemplateResponse(template));
    }

    @Operation(summary = "List WhatsApp templates")
    @GetMapping("/templates")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<WhatsAppTemplateResponse>> getTemplates() {
        var templates = whatsAppUseCase.getTemplates().stream()
                .map(this::toTemplateResponse)
                .toList();
        return ResponseEntity.ok(templates);
    }

    @Operation(summary = "Receive WhatsApp webhook events")
    @PostMapping("/webhook")
    public ResponseEntity<Void> receiveWebhook(@RequestBody WebhookPayload payload) {
        whatsAppUseCase.handleWebhook(payload);
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "Verify WhatsApp webhook")
    @GetMapping("/webhook")
    public ResponseEntity<String> verifyWebhook(
            @RequestParam("hub.mode") String mode,
            @RequestParam("hub.verify_token") String token,
            @RequestParam("hub.challenge") String challenge) {
        var result = whatsAppUseCase.verifyWebhook(mode, token, challenge);
        if (result == null) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return ResponseEntity.ok(result);
    }

    private WhatsAppMessageResponse toMessageResponse(br.com.imperiosites.crm.core.domain.entity.WhatsAppMessage msg) {
        return new WhatsAppMessageResponse(
                msg.id(), msg.tenantId(), msg.conversationId(),
                msg.fromNumber(), msg.toNumber(), msg.content(),
                msg.messageType(), msg.waMessageId(), msg.status(),
                msg.direction(), msg.mediaUrl(), msg.sentAt(), msg.createdAt()
        );
    }

    private WhatsAppConversationResponse toConversationResponse(br.com.imperiosites.crm.core.domain.entity.WhatsAppConversation conv) {
        return new WhatsAppConversationResponse(
                conv.id(), conv.tenantId(), conv.personId(), conv.companyId(),
                conv.contactNumber(), conv.contactName(), conv.lastMessage(),
                conv.unreadCount(), conv.status(), conv.assignedTo(),
                conv.createdAt(), conv.updatedAt()
        );
    }

    private WhatsAppTemplateResponse toTemplateResponse(br.com.imperiosites.crm.core.domain.entity.WhatsAppTemplate template) {
        return new WhatsAppTemplateResponse(
                template.id(), template.tenantId(), template.name(),
                template.language(), template.category(), template.bodyContent(),
                template.waTemplateId(), template.status().name(), template.createdAt()
        );
    }
}
