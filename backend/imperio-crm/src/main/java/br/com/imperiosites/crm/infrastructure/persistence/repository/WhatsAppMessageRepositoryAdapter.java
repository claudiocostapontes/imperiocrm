package br.com.imperiosites.crm.infrastructure.persistence.repository;

import br.com.imperiosites.crm.core.domain.entity.WhatsAppMessage;
import br.com.imperiosites.crm.core.domain.repository.WhatsAppMessageRepository;
import br.com.imperiosites.crm.infrastructure.persistence.entity.WhatsAppMessageEntity;
import br.com.imperiosites.crm.shared.enums.WhatsAppMessageStatus;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
public class WhatsAppMessageRepositoryAdapter implements WhatsAppMessageRepository {

    private final WhatsAppMessageJpaRepository jpaRepository;

    public WhatsAppMessageRepositoryAdapter(WhatsAppMessageJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public WhatsAppMessage save(WhatsAppMessage message) {
        return jpaRepository.save(new WhatsAppMessageEntity(message)).toDomain();
    }

    @Override
    public List<WhatsAppMessage> findByConversationId(UUID conversationId) {
        return jpaRepository.findByConversationId(conversationId).stream()
                .map(WhatsAppMessageEntity::toDomain)
                .toList();
    }

    @Override
    public List<WhatsAppMessage> findByTenantIdAndFromNumber(UUID tenantId, String fromNumber) {
        return jpaRepository.findByTenantIdAndFromNumber(tenantId, fromNumber).stream()
                .map(WhatsAppMessageEntity::toDomain)
                .toList();
    }

    @Override
    public List<WhatsAppMessage> findByStatus(WhatsAppMessageStatus status) {
        return jpaRepository.findByStatus(status).stream()
                .map(WhatsAppMessageEntity::toDomain)
                .toList();
    }
}
