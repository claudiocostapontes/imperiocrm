package br.com.imperiosites.crm.core.domain.entity;

import br.com.imperiosites.crm.shared.enums.WhatsAppMessageDirection;
import br.com.imperiosites.crm.shared.enums.WhatsAppMessageStatus;

import java.time.LocalDateTime;
import java.util.UUID;

public record WhatsAppMessage(
        UUID id,
        UUID tenantId,
        UUID conversationId,
        String fromNumber,
        String toNumber,
        String content,
        MessageType messageType,
        String waMessageId,
        WhatsAppMessageStatus status,
        WhatsAppMessageDirection direction,
        String mediaUrl,
        LocalDateTime sentAt,
        LocalDateTime deliveredAt,
        LocalDateTime readAt,
        LocalDateTime createdAt
) {
    public enum MessageType {
        TEXT, TEMPLATE, IMAGE, DOCUMENT
    }

    public WhatsAppMessage {
        if (tenantId == null) throw new IllegalArgumentException("tenantId cannot be null");
        if (fromNumber == null || fromNumber.isBlank()) throw new IllegalArgumentException("fromNumber cannot be blank");
        if (toNumber == null || toNumber.isBlank()) throw new IllegalArgumentException("toNumber cannot be blank");
        if (direction == null) throw new IllegalArgumentException("direction cannot be null");
        if (status == null) status = WhatsAppMessageStatus.SENT;
        if (messageType == null) messageType = MessageType.TEXT;
    }
}
