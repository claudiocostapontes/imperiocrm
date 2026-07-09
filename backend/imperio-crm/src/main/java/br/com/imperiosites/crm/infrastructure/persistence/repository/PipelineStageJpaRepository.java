package br.com.imperiosites.crm.infrastructure.persistence.repository;

import br.com.imperiosites.crm.infrastructure.persistence.entity.PipelineStageEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface PipelineStageJpaRepository extends JpaRepository<PipelineStageEntity, UUID> {

    List<PipelineStageEntity> findByTenantIdOrderByStageOrder(UUID tenantId);

    boolean existsByTenantIdAndName(UUID tenantId, String name);
}
