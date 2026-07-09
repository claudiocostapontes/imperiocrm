package br.com.imperiosites.crm.infrastructure.web.dto.response;

import br.com.imperiosites.crm.core.domain.entity.WhatsAppMessage.MessageType;
import br.com.imperiosites.crm.shared.enums.WhatsAppConversationStatus;
import br.com.imperiosites.crm.shared.enums.WhatsAppMessageDirection;
import br.com.imperiosites.crm.shared.enums.WhatsAppMessageStatus;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDateTime;
import java.util.UUID;

public final class WhatsAppResponse {

    private WhatsAppResponse() {}

    public record WhatsAppMessageResponse(
            UUID id,
            @JsonProperty("tenant_id") UUID tenantId,
            @JsonProperty("conversation_id") UUID conversationId,
            @JsonProperty("from_number") String fromNumber,
            @JsonProperty("to_number") String toNumber,
            String content,
            @JsonProperty("message_type") MessageType messageType,
            @JsonProperty("wa_message_id") String waMessageId,
            WhatsAppMessageStatus status,
            WhatsAppMessageDirection direction,
            @JsonProperty("media_url") String mediaUrl,
            @JsonProperty("sent_at") LocalDateTime sentAt,
            @JsonProperty("created_at") LocalDateTime createdAt
    ) {}

    public record WhatsAppConversationResponse(
            UUID id,
            @JsonProperty("tenant_id") UUID tenantId,
            @JsonProperty("person_id") UUID personId,
            @JsonProperty("company_id") UUID companyId,
            @JsonProperty("contact_number") String contactNumber,
            @JsonProperty("contact_name") String contactName,
            @JsonProperty("last_message") String lastMessage,
            @JsonProperty("unread_count") int unreadCount,
            WhatsAppConversationStatus status,
            @JsonProperty("assigned_to") UUID assignedTo,
            @JsonProperty("created_at") LocalDateTime createdAt,
            @JsonProperty("updated_at") LocalDateTime updatedAt
    ) {}

    public record WhatsAppTemplateResponse(
            UUID id,
            @JsonProperty("tenant_id") UUID tenantId,
            String name,
            String language,
            String category,
            @JsonProperty("body_content") String bodyContent,
            @JsonProperty("wa_template_id") String waTemplateId,
            String status,
            @JsonProperty("created_at") LocalDateTime createdAt
    ) {}
}
