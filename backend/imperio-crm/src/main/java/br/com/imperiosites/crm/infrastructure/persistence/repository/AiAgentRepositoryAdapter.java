package br.com.imperiosites.crm.infrastructure.persistence.repository;

import br.com.imperiosites.crm.core.domain.entity.AiAgent;
import br.com.imperiosites.crm.core.domain.repository.AiAgentRepository;
import br.com.imperiosites.crm.infrastructure.persistence.entity.AiAgentEntity;
import br.com.imperiosites.crm.shared.enums.AgentType;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class AiAgentRepositoryAdapter implements AiAgentRepository {

    private final AiAgentJpaRepository jpaRepository;

    public AiAgentRepositoryAdapter(AiAgentJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public AiAgent save(AiAgent agent) {
        return jpaRepository.save(new AiAgentEntity(agent)).toDomain();
    }

    @Override
    public Optional<AiAgent> findById(UUID id) {
        return jpaRepository.findById(id).map(AiAgentEntity::toDomain);
    }

    @Override
    public List<AiAgent> findByTenantId(UUID tenantId) {
        return jpaRepository.findByTenantId(tenantId).stream()
                .map(AiAgentEntity::toDomain)
                .toList();
    }

    @Override
    public List<AiAgent> findByTenantIdAndType(UUID tenantId, AgentType type) {
        return jpaRepository.findByTenantIdAndType(tenantId, type).stream()
                .map(AiAgentEntity::toDomain)
                .toList();
    }

    @Override
    public void deleteById(UUID id) {
        jpaRepository.deleteById(id);
    }
}
