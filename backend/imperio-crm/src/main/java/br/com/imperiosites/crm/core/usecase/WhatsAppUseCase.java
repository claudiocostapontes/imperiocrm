package br.com.imperiosites.crm.core.usecase;

import br.com.imperiosites.crm.core.domain.entity.WhatsAppConversation;
import br.com.imperiosites.crm.core.domain.entity.WhatsAppMessage;
import br.com.imperiosites.crm.core.domain.entity.WhatsAppMessage.MessageType;
import br.com.imperiosites.crm.core.domain.entity.WhatsAppTemplate;
import br.com.imperiosites.crm.core.domain.entity.WhatsAppTemplate.TemplateStatus;
import br.com.imperiosites.crm.core.domain.repository.WhatsAppConversationRepository;
import br.com.imperiosites.crm.core.domain.repository.WhatsAppMessageRepository;
import br.com.imperiosites.crm.core.domain.repository.WhatsAppTemplateRepository;
import br.com.imperiosites.crm.infrastructure.integration.whatsapp.WhatsAppCloudApiClient;
import br.com.imperiosites.crm.infrastructure.integration.whatsapp.WhatsAppProperties;
import br.com.imperiosites.crm.infrastructure.integration.whatsapp.WhatsAppWebhookService;
import br.com.imperiosites.crm.infrastructure.integration.whatsapp.dto.WhatsAppApiResponse;
import br.com.imperiosites.crm.infrastructure.integration.whatsapp.dto.WebhookPayload;
import br.com.imperiosites.crm.infrastructure.multitenant.TenantContext;
import br.com.imperiosites.crm.infrastructure.web.dto.request.WhatsAppRequest.CreateTemplateRequest;
import br.com.imperiosites.crm.infrastructure.web.dto.request.WhatsAppRequest.SendMessageRequest;
import br.com.imperiosites.crm.shared.enums.WhatsAppConversationStatus;
import br.com.imperiosites.crm.shared.enums.WhatsAppMessageDirection;
import br.com.imperiosites.crm.shared.enums.WhatsAppMessageStatus;
import br.com.imperiosites.crm.shared.exception.NotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@Transactional
public class WhatsAppUseCase {

    private static final Logger log = LoggerFactory.getLogger(WhatsAppUseCase.class);

    private final WhatsAppCloudApiClient apiClient;
    private final WhatsAppProperties properties;
    private final WhatsAppMessageRepository messageRepository;
    private final WhatsAppConversationRepository conversationRepository;
    private final WhatsAppTemplateRepository templateRepository;
    private final WhatsAppWebhookService webhookService;

    public WhatsAppUseCase(WhatsAppCloudApiClient apiClient,
                           WhatsAppProperties properties,
                           WhatsAppMessageRepository messageRepository,
                           WhatsAppConversationRepository conversationRepository,
                           WhatsAppTemplateRepository templateRepository,
                           WhatsAppWebhookService webhookService) {
        this.apiClient = apiClient;
        this.properties = properties;
        this.messageRepository = messageRepository;
        this.conversationRepository = conversationRepository;
        this.templateRepository = templateRepository;
        this.webhookService = webhookService;
    }

    public WhatsAppMessage sendMessage(SendMessageRequest request) {
        var tenantId = getTenantId();
        var auth = "Bearer " + properties.getApiToken();

        var conversation = findOrCreateConversation(tenantId, request.toNumber(), request.personId(), request.companyId());

        Map<String, Object> apiRequest;
        MessageType type;

        if (request.messageType() == MessageType.TEMPLATE) {
            apiRequest = buildTemplateRequest(request.toNumber(), request.content());
            type = MessageType.TEMPLATE;
        } else {
            apiRequest = buildTextRequest(request.toNumber(), request.content());
            type = MessageType.TEXT;
        }

        WhatsAppApiResponse response;
        try {
            response = apiClient.sendMessage(properties.getPhoneNumberId(), apiRequest, auth);
        } catch (Exception e) {
            log.error("Failed to send WhatsApp message: {}", e.getMessage(), e);
            var failedMessage = new WhatsAppMessage(
                    UUID.randomUUID(), tenantId, conversation.id(),
                    properties.getPhoneNumberId(), request.toNumber(),
                    request.content(), type, null,
                    WhatsAppMessageStatus.FAILED, WhatsAppMessageDirection.OUTBOUND,
                    null, LocalDateTime.now(), null, null, LocalDateTime.now()
            );
            return messageRepository.save(failedMessage);
        }

        var waMessageId = response.messages() != null && !response.messages().isEmpty()
                ? response.messages().getFirst().id() : null;

        var message = new WhatsAppMessage(
                UUID.randomUUID(), tenantId, conversation.id(),
                properties.getPhoneNumberId(), request.toNumber(),
                request.content(), type, waMessageId,
                WhatsAppMessageStatus.SENT, WhatsAppMessageDirection.OUTBOUND,
                null, LocalDateTime.now(), null, null, LocalDateTime.now()
        );

        messageRepository.save(message);

        conversationRepository.save(new WhatsAppConversation(
                conversation.id(), conversation.tenantId(),
                conversation.personId(), conversation.companyId(),
                conversation.contactNumber(), conversation.contactName(),
                request.content(), 0, conversation.status(),
                conversation.assignedTo(), conversation.createdAt(), LocalDateTime.now()
        ));

        return message;
    }

    @Transactional(readOnly = true)
    public List<WhatsAppConversation> getConversations() {
        var tenantId = getTenantId();
        return conversationRepository.findByTenantId(tenantId);
    }

    @Transactional(readOnly = true)
    public List<WhatsAppMessage> getMessages(UUID conversationId) {
        return messageRepository.findByConversationId(conversationId);
    }

    public void markAsRead(UUID messageId) {
        var tenantId = getTenantId();
        var messages = messageRepository.findByStatus(WhatsAppMessageStatus.SENT);
        for (var msg : messages) {
            if (msg.id().equals(messageId) && msg.tenantId().equals(tenantId)) {
                messageRepository.save(new WhatsAppMessage(
                        msg.id(), msg.tenantId(), msg.conversationId(),
                        msg.fromNumber(), msg.toNumber(), msg.content(),
                        msg.messageType(), msg.waMessageId(), WhatsAppMessageStatus.READ,
                        msg.direction(), msg.mediaUrl(),
                        msg.sentAt(), msg.deliveredAt(), LocalDateTime.now(), msg.createdAt()
                ));
                return;
            }
        }
        throw new NotFoundException("Message not found: " + messageId);
    }

    public void archiveConversation(UUID id) {
        var tenantId = getTenantId();
        var conversation = conversationRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Conversation not found: " + id));

        if (!conversation.tenantId().equals(tenantId)) {
            throw new NotFoundException("Conversation not found: " + id);
        }

        conversationRepository.save(new WhatsAppConversation(
                conversation.id(), conversation.tenantId(),
                conversation.personId(), conversation.companyId(),
                conversation.contactNumber(), conversation.contactName(),
                conversation.lastMessage(), conversation.unreadCount(),
                WhatsAppConversationStatus.ARCHIVED, conversation.assignedTo(),
                conversation.createdAt(), LocalDateTime.now()
        ));
    }

    public WhatsAppTemplate createTemplate(CreateTemplateRequest request) {
        var tenantId = getTenantId();
        var auth = "Bearer " + properties.getApiToken();

        var components = List.of(Map.of(
                "type", "BODY",
                "text", request.bodyContent()
        ));

        var apiRequest = Map.<String, Object>of(
                "name", request.name(),
                "language", request.language(),
                "category", request.category() != null ? request.category() : "UTILITY",
                "components", components
        );

        WhatsAppApiResponse response;
        try {
            response = apiClient.createTemplate(properties.getPhoneNumberId(), apiRequest, auth);
        } catch (Exception e) {
            log.error("Failed to create WhatsApp template: {}", e.getMessage(), e);
            var template = new WhatsAppTemplate(
                    UUID.randomUUID(), tenantId, request.name(),
                    request.language(), request.category(),
                    request.bodyContent(), null, null, null,
                    null, TemplateStatus.PENDING,
                    LocalDateTime.now(), LocalDateTime.now()
            );
            return templateRepository.save(template);
        }

        var waTemplateId = response.data() != null && !response.data().isEmpty()
                ? String.valueOf(response.data().getFirst().get("id")) : null;

        var template = new WhatsAppTemplate(
                UUID.randomUUID(), tenantId, request.name(),
                request.language(), request.category(),
                request.bodyContent(), null, null, null,
                waTemplateId, TemplateStatus.PENDING,
                LocalDateTime.now(), LocalDateTime.now()
        );

        return templateRepository.save(template);
    }

    @Transactional(readOnly = true)
    public List<WhatsAppTemplate> getTemplates() {
        var tenantId = getTenantId();
        return templateRepository.findByTenantId(tenantId);
    }

    public void handleWebhook(WebhookPayload payload) {
        webhookService.processWebhook(payload);
    }

    @Transactional(readOnly = true)
    public long getUnreadCount() {
        var tenantId = getTenantId();
        return conversationRepository.countByTenantIdAndStatus(tenantId, WhatsAppConversationStatus.ACTIVE);
    }

    public String verifyWebhook(String mode, String token, String challenge) {
        return webhookService.verifyWebhook(mode, token, challenge);
    }

    private WhatsAppConversation findOrCreateConversation(UUID tenantId, String toNumber,
                                                          UUID personId, UUID companyId) {
        var conversations = conversationRepository.findByTenantId(tenantId);

        for (var c : conversations) {
            if (c.contactNumber().equals(toNumber)) {
                return c;
            }
        }

        var conversation = new WhatsAppConversation(
                UUID.randomUUID(), tenantId, personId, companyId,
                toNumber, null, null, 0,
                WhatsAppConversationStatus.ACTIVE, null,
                LocalDateTime.now(), LocalDateTime.now()
        );

        return conversationRepository.save(conversation);
    }

    private Map<String, Object> buildTextRequest(String to, String text) {
        return Map.of(
                "messaging_product", "whatsapp",
                "recipient_type", "individual",
                "to", to,
                "type", "text",
                "text", Map.of("preview_url", true, "body", text)
        );
    }

    private Map<String, Object> buildTemplateRequest(String to, String templateName) {
        return Map.of(
                "messaging_product", "whatsapp",
                "recipient_type", "individual",
                "to", to,
                "type", "template",
                "template", Map.of(
                        "name", templateName,
                        "language", Map.of("code", "pt_BR")
                )
        );
    }

    private UUID getTenantId() {
        var tid = TenantContext.getTenantId();
        if (tid == null) throw new NotFoundException("Tenant context not found");
        return UUID.fromString(String.valueOf(tid));
    }
}
