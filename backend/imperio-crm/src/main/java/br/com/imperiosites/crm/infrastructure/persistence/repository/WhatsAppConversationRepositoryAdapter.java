package br.com.imperiosites.crm.infrastructure.persistence.repository;

import br.com.imperiosites.crm.core.domain.entity.WhatsAppConversation;
import br.com.imperiosites.crm.core.domain.repository.WhatsAppConversationRepository;
import br.com.imperiosites.crm.infrastructure.persistence.entity.WhatsAppConversationEntity;
import br.com.imperiosites.crm.shared.enums.WhatsAppConversationStatus;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class WhatsAppConversationRepositoryAdapter implements WhatsAppConversationRepository {

    private final WhatsAppConversationJpaRepository jpaRepository;

    public WhatsAppConversationRepositoryAdapter(WhatsAppConversationJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public WhatsAppConversation save(WhatsAppConversation conversation) {
        return jpaRepository.save(new WhatsAppConversationEntity(conversation)).toDomain();
    }

    @Override
    public Optional<WhatsAppConversation> findById(UUID id) {
        return jpaRepository.findById(id).map(WhatsAppConversationEntity::toDomain);
    }

    @Override
    public List<WhatsAppConversation> findByTenantId(UUID tenantId) {
        return jpaRepository.findByTenantId(tenantId).stream()
                .map(WhatsAppConversationEntity::toDomain)
                .toList();
    }

    @Override
    public List<WhatsAppConversation> findByAssignedTo(UUID assignedTo) {
        return jpaRepository.findByAssignedTo(assignedTo).stream()
                .map(WhatsAppConversationEntity::toDomain)
                .toList();
    }

    @Override
    public List<WhatsAppConversation> findByStatusOrderByUpdatedAtDesc(WhatsAppConversationStatus status) {
        return jpaRepository.findByStatusOrderByUpdatedAtDesc(status).stream()
                .map(WhatsAppConversationEntity::toDomain)
                .toList();
    }

    @Override
    public long countByTenantIdAndStatus(UUID tenantId, WhatsAppConversationStatus status) {
        return jpaRepository.countByTenantIdAndStatus(tenantId, status);
    }
}
