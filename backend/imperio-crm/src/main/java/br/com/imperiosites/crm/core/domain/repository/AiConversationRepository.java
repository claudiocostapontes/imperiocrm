package br.com.imperiosites.crm.core.domain.repository;

import br.com.imperiosites.crm.core.domain.entity.AiConversation;
import br.com.imperiosites.crm.shared.enums.AgentType;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.UUID;

public interface AiConversationRepository {
    AiConversation save(AiConversation conversation);
    List<AiConversation> findByTenantIdAndUserId(UUID tenantId, UUID userId, Pageable pageable);
    List<AiConversation> findByTenantIdAndAgentType(UUID tenantId, AgentType type, Pageable pageable);
    long countByTenantId(UUID tenantId);
}
