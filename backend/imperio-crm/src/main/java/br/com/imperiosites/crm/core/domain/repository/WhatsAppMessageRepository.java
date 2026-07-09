package br.com.imperiosites.crm.core.domain.repository;

import br.com.imperiosites.crm.core.domain.entity.WhatsAppMessage;
import br.com.imperiosites.crm.shared.enums.WhatsAppMessageStatus;

import java.util.List;
import java.util.UUID;

public interface WhatsAppMessageRepository {
    WhatsAppMessage save(WhatsAppMessage message);
    List<WhatsAppMessage> findByConversationId(UUID conversationId);
    List<WhatsAppMessage> findByTenantIdAndFromNumber(UUID tenantId, String fromNumber);
    List<WhatsAppMessage> findByStatus(WhatsAppMessageStatus status);
}
