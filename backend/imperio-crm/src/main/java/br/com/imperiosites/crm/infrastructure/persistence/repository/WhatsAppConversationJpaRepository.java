package br.com.imperiosites.crm.infrastructure.persistence.repository;

import br.com.imperiosites.crm.infrastructure.persistence.entity.WhatsAppConversationEntity;
import br.com.imperiosites.crm.shared.enums.WhatsAppConversationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface WhatsAppConversationJpaRepository extends JpaRepository<WhatsAppConversationEntity, UUID> {
    List<WhatsAppConversationEntity> findByTenantId(UUID tenantId);
    List<WhatsAppConversationEntity> findByAssignedTo(UUID assignedTo);
    List<WhatsAppConversationEntity> findByStatusOrderByUpdatedAtDesc(WhatsAppConversationStatus status);
    long countByTenantIdAndStatus(UUID tenantId, WhatsAppConversationStatus status);
}
