package br.com.imperiosites.crm.core.domain.repository;

import br.com.imperiosites.crm.core.domain.entity.AiAgent;
import br.com.imperiosites.crm.shared.enums.AgentType;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AiAgentRepository {
    AiAgent save(AiAgent agent);
    Optional<AiAgent> findById(UUID id);
    List<AiAgent> findByTenantId(UUID tenantId);
    List<AiAgent> findByTenantIdAndType(UUID tenantId, AgentType type);
    void deleteById(UUID id);
}
