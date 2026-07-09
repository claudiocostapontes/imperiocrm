package br.com.imperiosites.crm.infrastructure.integration.whatsapp;

import br.com.imperiosites.crm.core.domain.entity.WhatsAppConversation;
import br.com.imperiosites.crm.core.domain.entity.WhatsAppMessage;
import br.com.imperiosites.crm.core.domain.entity.WhatsAppMessage.MessageType;
import br.com.imperiosites.crm.core.domain.repository.WhatsAppConversationRepository;
import br.com.imperiosites.crm.core.domain.repository.WhatsAppMessageRepository;
import br.com.imperiosites.crm.infrastructure.integration.whatsapp.dto.WebhookPayload;
import br.com.imperiosites.crm.shared.enums.WhatsAppConversationStatus;
import br.com.imperiosites.crm.shared.enums.WhatsAppMessageDirection;
import br.com.imperiosites.crm.shared.enums.WhatsAppMessageStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class WhatsAppWebhookService {

    private static final Logger log = LoggerFactory.getLogger(WhatsAppWebhookService.class);

    private final WhatsAppMessageRepository messageRepository;
    private final WhatsAppConversationRepository conversationRepository;
    private final WhatsAppProperties properties;

    public WhatsAppWebhookService(WhatsAppMessageRepository messageRepository,
                                  WhatsAppConversationRepository conversationRepository,
                                  WhatsAppProperties properties) {
        this.messageRepository = messageRepository;
        this.conversationRepository = conversationRepository;
        this.properties = properties;
    }

    public String verifyWebhook(String mode, String token, String challenge) {
        if ("subscribe".equals(mode) && properties.getWebhookSecret().equals(token)) {
            log.info("WhatsApp webhook verified successfully");
            return challenge;
        }
        log.warn("WhatsApp webhook verification failed");
        return null;
    }

    public void processWebhook(WebhookPayload payload) {
        if (payload == null || payload.entry() == null) return;

        for (var entry : payload.entry()) {
            if (entry.changes() == null) continue;

            for (var change : entry.changes()) {
                if (change.value() == null) continue;

                var value = change.value();

                if (value.messages() != null) {
                    processIncomingMessages(value, entry.id());
                }

                if (value.statuses() != null) {
                    processStatusUpdates(value.statuses());
                }
            }
        }
    }

    private void processIncomingMessages(WebhookPayload.Value value, String entryId) {
        if (value.messages() == null) return;

        for (var msg : value.messages()) {
            try {
                var tenantId = resolveTenantId(value.metadata().phoneNumberId());
                if (tenantId == null) {
                    log.warn("No tenant found for phoneNumberId: {}", value.metadata().phoneNumberId());
                    continue;
                }

                var contactName = Optional.ofNullable(value.contacts())
                        .filter(c -> !c.isEmpty())
                        .map(c -> c.getFirst().profile().name())
                        .orElse(null);

                var conversation = findOrCreateConversation(tenantId, msg.from(), contactName);

                var content = resolveContent(msg);
                var messageType = resolveMessageType(msg);

                var message = new WhatsAppMessage(
                        UUID.randomUUID(), tenantId, conversation.id(),
                        msg.from(), value.metadata().displayPhoneNumber(),
                        content, messageType, msg.id(),
                        WhatsAppMessageStatus.DELIVERED, WhatsAppMessageDirection.INBOUND,
                        resolveMediaUrl(msg), LocalDateTime.now(), null, null, LocalDateTime.now()
                );

                messageRepository.save(message);

                conversationRepository.save(new WhatsAppConversation(
                        conversation.id(), conversation.tenantId(),
                        conversation.personId(), conversation.companyId(),
                        conversation.contactNumber(), conversation.contactName(),
                        content, 0, conversation.status(),
                        conversation.assignedTo(), conversation.createdAt(), LocalDateTime.now()
                ));

            } catch (Exception e) {
                log.error("Error processing incoming message: {}", e.getMessage(), e);
            }
        }
    }

    private void processStatusUpdates(List<WebhookPayload.Status> statuses) {
        for (var status : statuses) {
            try {
                var messages = messageRepository.findByStatus(WhatsAppMessageStatus.SENT);
                for (var msg : messages) {
                    if (status.id().equals(msg.waMessageId())) {
                        var newStatus = switch (status.status()) {
                            case "delivered" -> WhatsAppMessageStatus.DELIVERED;
                            case "read" -> WhatsAppMessageStatus.READ;
                            case "failed" -> WhatsAppMessageStatus.FAILED;
                            default -> msg.status();
                        };

                        var now = LocalDateTime.now();
                        messageRepository.save(new WhatsAppMessage(
                                msg.id(), msg.tenantId(), msg.conversationId(),
                                msg.fromNumber(), msg.toNumber(), msg.content(),
                                msg.messageType(), msg.waMessageId(), newStatus,
                                msg.direction(), msg.mediaUrl(),
                                msg.sentAt(), "delivered".equals(status.status()) ? now : msg.deliveredAt(),
                                "read".equals(status.status()) ? now : msg.readAt(),
                                msg.createdAt()
                        ));
                        break;
                    }
                }
            } catch (Exception e) {
                log.error("Error processing status update: {}", e.getMessage(), e);
            }
        }
    }

    private UUID resolveTenantId(String phoneNumberId) {
        if (phoneNumberId.equals(properties.getPhoneNumberId())) {
            return null;
        }
        return null;
    }

    private WhatsAppConversation findOrCreateConversation(UUID tenantId, String fromNumber, String contactName) {
        var existing = conversationRepository.findByTenantId(tenantId);
        var messages = messageRepository.findByTenantIdAndFromNumber(tenantId, fromNumber);

        if (!messages.isEmpty()) {
            var convId = messages.getFirst().conversationId();
            if (convId != null) {
                var convOpt = conversationRepository.findById(convId);
                if (convOpt.isPresent()) {
                    return convOpt.get();
                }
            }
        }

        var conversations = existing.stream()
                .filter(c -> c.contactNumber().equals(fromNumber))
                .toList();

        if (!conversations.isEmpty()) {
            return conversations.getFirst();
        }

        var conversation = new WhatsAppConversation(
                UUID.randomUUID(), tenantId, null, null,
                fromNumber, contactName, null, 0,
                WhatsAppConversationStatus.ACTIVE, null,
                LocalDateTime.now(), LocalDateTime.now()
        );

        return conversationRepository.save(conversation);
    }

    private String resolveContent(WebhookPayload.Message msg) {
        if (msg.text() != null) return msg.text().body();
        return switch (msg.type()) {
            case "image" -> msg.image() != null ? msg.image().id() : null;
            case "document" -> msg.document() != null ? msg.document().filename() : null;
            default -> null;
        };
    }

    private MessageType resolveMessageType(WebhookPayload.Message msg) {
        return switch (msg.type()) {
            case "text" -> MessageType.TEXT;
            case "image" -> MessageType.IMAGE;
            case "document" -> MessageType.DOCUMENT;
            default -> MessageType.TEXT;
        };
    }

    private String resolveMediaUrl(WebhookPayload.Message msg) {
        return switch (msg.type()) {
            case "image" -> msg.image() != null ? msg.image().link() : null;
            case "document" -> msg.document() != null ? msg.document().link() : null;
            default -> null;
        };
    }
}
