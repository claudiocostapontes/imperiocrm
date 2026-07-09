package br.com.imperiosites.crm.infrastructure.persistence.repository;

import br.com.imperiosites.crm.infrastructure.persistence.entity.AiAgentEntity;
import br.com.imperiosites.crm.shared.enums.AgentType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface AiAgentJpaRepository extends JpaRepository<AiAgentEntity, UUID> {

    List<AiAgentEntity> findByTenantId(UUID tenantId);

    List<AiAgentEntity> findByTenantIdAndType(UUID tenantId, AgentType type);

    boolean existsByTenantIdAndName(UUID tenantId, String name);
}
