package br.com.imperiosites.crm.infrastructure.persistence.repository;

import br.com.imperiosites.crm.infrastructure.persistence.entity.DealEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public interface DealJpaRepository extends JpaRepository<DealEntity, UUID> {

    List<DealEntity> findByTenantIdOrderByCreatedAtDesc(UUID tenantId);

    List<DealEntity> findByTenantIdAndPipelineStageId(UUID tenantId, UUID stageId);

    List<DealEntity> findByTenantIdAndCompanyId(UUID tenantId, UUID companyId);

    long countByTenantIdAndPipelineStageId(UUID tenantId, UUID stageId);

    long countByTenantId(UUID tenantId);

    @Query("SELECT COALESCE(SUM(d.value), 0) FROM DealEntity d WHERE d.tenantId = :tenantId")
    BigDecimal sumByTenantId(@Param("tenantId") UUID tenantId);

    @Query("SELECT COUNT(d) FROM DealEntity d WHERE d.tenantId = :tenantId AND d.closedAt IS NOT NULL AND d.lostReason IS NULL")
    long countWonByTenantId(@Param("tenantId") UUID tenantId);

    @Query("SELECT COALESCE(SUM(d.value), 0) FROM DealEntity d WHERE d.tenantId = :tenantId AND d.closedAt IS NOT NULL AND d.lostReason IS NULL")
    BigDecimal sumWonValueByTenantId(@Param("tenantId") UUID tenantId);

    @Query("SELECT COALESCE(SUM(d.value), 0) FROM DealEntity d WHERE d.tenantId = :tenantId AND d.pipelineStageId = :stageId")
    BigDecimal sumValueByTenantIdAndPipelineStageId(@Param("tenantId") UUID tenantId, @Param("stageId") UUID stageId);
}
