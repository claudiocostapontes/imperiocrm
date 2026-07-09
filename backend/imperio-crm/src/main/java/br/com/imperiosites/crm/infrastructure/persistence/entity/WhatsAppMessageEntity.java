package br.com.imperiosites.crm.infrastructure.persistence.entity;

import br.com.imperiosites.crm.core.domain.entity.WhatsAppMessage;
import br.com.imperiosites.crm.core.domain.entity.WhatsAppMessage.MessageType;
import br.com.imperiosites.crm.shared.enums.WhatsAppMessageDirection;
import br.com.imperiosites.crm.shared.enums.WhatsAppMessageStatus;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "whatsapp_messages", indexes = {
    @Index(name = "idx_wp_messages_conversation", columnList = "conversationId"),
    @Index(name = "idx_wp_messages_status", columnList = "status")
})
public class WhatsAppMessageEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;

    @Column(name = "conversation_id")
    private UUID conversationId;

    @Column(name = "from_number", nullable = false, length = 20)
    private String fromNumber;

    @Column(name = "to_number", nullable = false, length = 20)
    private String toNumber;

    @Column(columnDefinition = "TEXT")
    private String content;

    @Enumerated(EnumType.STRING)
    @Column(name = "message_type", nullable = false, length = 20)
    private MessageType messageType;

    @Column(name = "wa_message_id", length = 255)
    private String waMessageId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private WhatsAppMessageStatus status;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private WhatsAppMessageDirection direction;

    @Column(name = "media_url", length = 500)
    private String mediaUrl;

    @Column(name = "sent_at")
    private LocalDateTime sentAt;

    @Column(name = "delivered_at")
    private LocalDateTime deliveredAt;

    @Column(name = "read_at")
    private LocalDateTime readAt;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public WhatsAppMessageEntity() {}

    public WhatsAppMessageEntity(WhatsAppMessage message) {
        this.id = message.id();
        this.tenantId = message.tenantId();
        this.conversationId = message.conversationId();
        this.fromNumber = message.fromNumber();
        this.toNumber = message.toNumber();
        this.content = message.content();
        this.messageType = message.messageType();
        this.waMessageId = message.waMessageId();
        this.status = message.status();
        this.direction = message.direction();
        this.mediaUrl = message.mediaUrl();
        this.sentAt = message.sentAt();
        this.deliveredAt = message.deliveredAt();
        this.readAt = message.readAt();
    }

    public WhatsAppMessage toDomain() {
        return new WhatsAppMessage(id, tenantId, conversationId, fromNumber, toNumber,
                content, messageType, waMessageId, status, direction, mediaUrl,
                sentAt, deliveredAt, readAt, createdAt);
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getTenantId() { return tenantId; }
    public void setTenantId(UUID tenantId) { this.tenantId = tenantId; }
    public UUID getConversationId() { return conversationId; }
    public void setConversationId(UUID conversationId) { this.conversationId = conversationId; }
    public String getFromNumber() { return fromNumber; }
    public void setFromNumber(String fromNumber) { this.fromNumber = fromNumber; }
    public String getToNumber() { return toNumber; }
    public void setToNumber(String toNumber) { this.toNumber = toNumber; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public MessageType getMessageType() { return messageType; }
    public void setMessageType(MessageType messageType) { this.messageType = messageType; }
    public String getWaMessageId() { return waMessageId; }
    public void setWaMessageId(String waMessageId) { this.waMessageId = waMessageId; }
    public WhatsAppMessageStatus getStatus() { return status; }
    public void setStatus(WhatsAppMessageStatus status) { this.status = status; }
    public WhatsAppMessageDirection getDirection() { return direction; }
    public void setDirection(WhatsAppMessageDirection direction) { this.direction = direction; }
    public String getMediaUrl() { return mediaUrl; }
    public void setMediaUrl(String mediaUrl) { this.mediaUrl = mediaUrl; }
    public LocalDateTime getSentAt() { return sentAt; }
    public void setSentAt(LocalDateTime sentAt) { this.sentAt = sentAt; }
    public LocalDateTime getDeliveredAt() { return deliveredAt; }
    public void setDeliveredAt(LocalDateTime deliveredAt) { this.deliveredAt = deliveredAt; }
    public LocalDateTime getReadAt() { return readAt; }
    public void setReadAt(LocalDateTime readAt) { this.readAt = readAt; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
