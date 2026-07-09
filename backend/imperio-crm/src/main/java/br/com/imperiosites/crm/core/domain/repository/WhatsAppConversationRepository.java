package br.com.imperiosites.crm.core.domain.repository;

import br.com.imperiosites.crm.core.domain.entity.WhatsAppConversation;
import br.com.imperiosites.crm.shared.enums.WhatsAppConversationStatus;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface WhatsAppConversationRepository {
    WhatsAppConversation save(WhatsAppConversation conversation);
    Optional<WhatsAppConversation> findById(UUID id);
    List<WhatsAppConversation> findByTenantId(UUID tenantId);
    List<WhatsAppConversation> findByAssignedTo(UUID assignedTo);
    List<WhatsAppConversation> findByStatusOrderByUpdatedAtDesc(WhatsAppConversationStatus status);
    long countByTenantIdAndStatus(UUID tenantId, WhatsAppConversationStatus status);
}
