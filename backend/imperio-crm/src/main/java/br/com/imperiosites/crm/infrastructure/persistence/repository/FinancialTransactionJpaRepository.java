package br.com.imperiosites.crm.infrastructure.persistence.repository;

import br.com.imperiosites.crm.infrastructure.persistence.entity.FinancialTransactionEntity;
import br.com.imperiosites.crm.shared.enums.TransactionStatus;
import br.com.imperiosites.crm.shared.enums.TransactionType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface FinancialTransactionJpaRepository extends JpaRepository<FinancialTransactionEntity, UUID> {

    List<FinancialTransactionEntity> findByTenantId(UUID tenantId);

    List<FinancialTransactionEntity> findByTenantIdAndType(UUID tenantId, TransactionType type);

    List<FinancialTransactionEntity> findByTenantIdAndStatus(UUID tenantId, TransactionStatus status);

    List<FinancialTransactionEntity> findByTenantIdAndDueDateBetween(UUID tenantId, LocalDate start, LocalDate end);

    List<FinancialTransactionEntity> findByTenantIdAndCreatedAtBetween(UUID tenantId, LocalDateTime start, LocalDateTime end);

    @Query("SELECT COALESCE(SUM(t.amount), 0) FROM FinancialTransactionEntity t WHERE t.tenantId = :tenantId AND t.type = :type AND t.status = :status")
    BigDecimal sumByTenantIdAndTypeAndStatus(@Param("tenantId") UUID tenantId, @Param("type") TransactionType type, @Param("status") TransactionStatus status);

    @Query("SELECT COALESCE(SUM(t.amount), 0) FROM FinancialTransactionEntity t WHERE t.tenantId = :tenantId AND t.type = :type AND t.status = :status AND t.dueDate BETWEEN :start AND :end")
    BigDecimal sumByTenantIdAndTypeAndStatusAndDueDateBetween(@Param("tenantId") UUID tenantId, @Param("type") TransactionType type, @Param("status") TransactionStatus status, @Param("start") LocalDate start, @Param("end") LocalDate end);

    @Query("SELECT COALESCE(SUM(t.amount), 0) FROM FinancialTransactionEntity t WHERE t.tenantId = :tenantId AND t.type = :type")
    BigDecimal sumByTenantIdAndType(@Param("tenantId") UUID tenantId, @Param("type") TransactionType type);

    long countByTenantIdAndStatus(UUID tenantId, TransactionStatus status);

    @Query("SELECT t FROM FinancialTransactionEntity t WHERE t.tenantId = :tenantId AND t.status = 'PENDING' AND t.dueDate < :now")
    List<FinancialTransactionEntity> findOverdue(@Param("tenantId") UUID tenantId, @Param("now") LocalDate now);
}
