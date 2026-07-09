package br.com.imperiosites.crm.core.domain.repository;

import br.com.imperiosites.crm.core.domain.entity.Deal;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DealRepository {
    Deal save(Deal deal);
    Optional<Deal> findById(UUID id);
    List<Deal> findByTenantId(UUID tenantId);
    List<Deal> findByTenantIdAndPipelineStageId(UUID tenantId, UUID stageId);
    List<Deal> findByTenantIdAndCompanyId(UUID tenantId, UUID companyId);
    long countByTenantIdAndPipelineStageId(UUID tenantId, UUID stageId);
    BigDecimal sumByTenantId(UUID tenantId);
    long countByTenantId(UUID tenantId);
    long countWonByTenantId(UUID tenantId);
    BigDecimal sumWonValueByTenantId(UUID tenantId);
    BigDecimal sumValueByTenantIdAndPipelineStageId(UUID tenantId, UUID stageId);
    void deleteById(UUID id);
}
