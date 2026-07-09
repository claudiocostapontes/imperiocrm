package br.com.imperiosites.crm.infrastructure.persistence.repository;

import br.com.imperiosites.crm.core.domain.entity.PipelineStage;
import br.com.imperiosites.crm.core.domain.repository.PipelineStageRepository;
import br.com.imperiosites.crm.infrastructure.persistence.entity.PipelineStageEntity;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class PipelineStageRepositoryAdapter implements PipelineStageRepository {

    private final PipelineStageJpaRepository jpaRepository;

    public PipelineStageRepositoryAdapter(PipelineStageJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public PipelineStage save(PipelineStage stage) {
        return jpaRepository.save(new PipelineStageEntity(stage)).toDomain();
    }

    @Override
    public Optional<PipelineStage> findById(UUID id) {
        return jpaRepository.findById(id).map(PipelineStageEntity::toDomain);
    }

    @Override
    public List<PipelineStage> findByTenantIdOrderByStageOrder(UUID tenantId) {
        return jpaRepository.findByTenantIdOrderByStageOrder(tenantId).stream()
                .map(PipelineStageEntity::toDomain)
                .toList();
    }

    @Override
    public void deleteById(UUID id) {
        jpaRepository.deleteById(id);
    }

    @Override
    public boolean existsByTenantIdAndName(UUID tenantId, String name) {
        return jpaRepository.existsByTenantIdAndName(tenantId, name);
    }
}
