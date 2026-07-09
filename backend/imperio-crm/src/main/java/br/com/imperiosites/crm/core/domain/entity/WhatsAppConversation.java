package br.com.imperiosites.crm.core.domain.entity;

import br.com.imperiosites.crm.shared.enums.WhatsAppConversationStatus;

import java.time.LocalDateTime;
import java.util.UUID;

public record WhatsAppConversation(
        UUID id,
        UUID tenantId,
        UUID personId,
        UUID companyId,
        String contactNumber,
        String contactName,
        String lastMessage,
        int unreadCount,
        WhatsAppConversationStatus status,
        UUID assignedTo,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public WhatsAppConversation {
        if (tenantId == null) throw new IllegalArgumentException("tenantId cannot be null");
        if (contactNumber == null || contactNumber.isBlank())
            throw new IllegalArgumentException("contactNumber cannot be blank");
        if (status == null) status = WhatsAppConversationStatus.ACTIVE;
    }
}
