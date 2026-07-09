package br.com.imperiosites.crm.infrastructure.persistence.repository;

import br.com.imperiosites.crm.core.domain.entity.Deal;
import br.com.imperiosites.crm.core.domain.repository.DealRepository;
import br.com.imperiosites.crm.infrastructure.persistence.entity.DealEntity;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class DealRepositoryAdapter implements DealRepository {

    private final DealJpaRepository jpaRepository;

    public DealRepositoryAdapter(DealJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Deal save(Deal deal) {
        return jpaRepository.save(new DealEntity(deal)).toDomain();
    }

    @Override
    public Optional<Deal> findById(UUID id) {
        return jpaRepository.findById(id).map(DealEntity::toDomain);
    }

    @Override
    public List<Deal> findByTenantId(UUID tenantId) {
        return jpaRepository.findByTenantIdOrderByCreatedAtDesc(tenantId).stream()
                .map(DealEntity::toDomain)
                .toList();
    }

    @Override
    public List<Deal> findByTenantIdAndPipelineStageId(UUID tenantId, UUID stageId) {
        return jpaRepository.findByTenantIdAndPipelineStageId(tenantId, stageId).stream()
                .map(DealEntity::toDomain)
                .toList();
    }

    @Override
    public List<Deal> findByTenantIdAndCompanyId(UUID tenantId, UUID companyId) {
        return jpaRepository.findByTenantIdAndCompanyId(tenantId, companyId).stream()
                .map(DealEntity::toDomain)
                .toList();
    }

    @Override
    public long countByTenantIdAndPipelineStageId(UUID tenantId, UUID stageId) {
        return jpaRepository.countByTenantIdAndPipelineStageId(tenantId, stageId);
    }

    @Override
    public BigDecimal sumByTenantId(UUID tenantId) {
        return jpaRepository.sumByTenantId(tenantId);
    }

    @Override
    public long countByTenantId(UUID tenantId) {
        return jpaRepository.countByTenantId(tenantId);
    }

    @Override
    public long countWonByTenantId(UUID tenantId) {
        return jpaRepository.countWonByTenantId(tenantId);
    }

    @Override
    public BigDecimal sumWonValueByTenantId(UUID tenantId) {
        return jpaRepository.sumWonValueByTenantId(tenantId);
    }

    @Override
    public BigDecimal sumValueByTenantIdAndPipelineStageId(UUID tenantId, UUID stageId) {
        return jpaRepository.sumValueByTenantIdAndPipelineStageId(tenantId, stageId);
    }

    @Override
    public void deleteById(UUID id) {
        jpaRepository.deleteById(id);
    }
}
