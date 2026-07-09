package br.com.imperiosites.crm.infrastructure.persistence.repository;

import br.com.imperiosites.crm.core.domain.entity.AiConversation;
import br.com.imperiosites.crm.core.domain.repository.AiConversationRepository;
import br.com.imperiosites.crm.infrastructure.persistence.entity.AiConversationEntity;
import br.com.imperiosites.crm.shared.enums.AgentType;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
public class AiConversationRepositoryAdapter implements AiConversationRepository {

    private final AiConversationJpaRepository jpaRepository;

    public AiConversationRepositoryAdapter(AiConversationJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public AiConversation save(AiConversation conversation) {
        return jpaRepository.save(new AiConversationEntity(conversation)).toDomain();
    }

    @Override
    public List<AiConversation> findByTenantIdAndUserId(UUID tenantId, UUID userId, Pageable pageable) {
        return jpaRepository.findByTenantIdAndUserId(tenantId, userId, pageable).stream()
                .map(AiConversationEntity::toDomain)
                .toList();
    }

    @Override
    public List<AiConversation> findByTenantIdAndAgentType(UUID tenantId, AgentType type, Pageable pageable) {
        return jpaRepository.findByTenantIdAndAgentType(tenantId, type, pageable).stream()
                .map(AiConversationEntity::toDomain)
                .toList();
    }

    @Override
    public long countByTenantId(UUID tenantId) {
        return jpaRepository.countByTenantId(tenantId);
    }
}
