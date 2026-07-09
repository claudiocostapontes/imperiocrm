package br.com.imperiosites.crm.infrastructure.persistence.repository;

import br.com.imperiosites.crm.infrastructure.persistence.entity.WhatsAppMessageEntity;
import br.com.imperiosites.crm.shared.enums.WhatsAppMessageStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface WhatsAppMessageJpaRepository extends JpaRepository<WhatsAppMessageEntity, UUID> {
    List<WhatsAppMessageEntity> findByConversationId(UUID conversationId);
    List<WhatsAppMessageEntity> findByTenantIdAndFromNumber(UUID tenantId, String fromNumber);
    List<WhatsAppMessageEntity> findByStatus(WhatsAppMessageStatus status);
}
