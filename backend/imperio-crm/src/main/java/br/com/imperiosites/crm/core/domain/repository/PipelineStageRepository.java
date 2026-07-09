package br.com.imperiosites.crm.core.domain.repository;

import br.com.imperiosites.crm.core.domain.entity.PipelineStage;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PipelineStageRepository {
    PipelineStage save(PipelineStage stage);
    Optional<PipelineStage> findById(UUID id);
    List<PipelineStage> findByTenantIdOrderByStageOrder(UUID tenantId);
    void deleteById(UUID id);
    boolean existsByTenantIdAndName(UUID tenantId, String name);
}
