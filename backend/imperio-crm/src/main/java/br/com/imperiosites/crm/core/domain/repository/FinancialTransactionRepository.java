package br.com.imperiosites.crm.core.domain.repository;

import br.com.imperiosites.crm.core.domain.entity.FinancialTransaction;
import br.com.imperiosites.crm.shared.enums.TransactionStatus;
import br.com.imperiosites.crm.shared.enums.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface FinancialTransactionRepository {
    FinancialTransaction save(FinancialTransaction transaction);
    Optional<FinancialTransaction> findById(UUID id);
    List<FinancialTransaction> findByTenantId(UUID tenantId);
    List<FinancialTransaction> findByTenantIdAndType(UUID tenantId, TransactionType type);
    List<FinancialTransaction> findByTenantIdAndStatus(UUID tenantId, TransactionStatus status);
    List<FinancialTransaction> findByTenantIdAndDueDateBetween(UUID tenantId, LocalDate start, LocalDate end);
    List<FinancialTransaction> findByTenantIdAndCreatedAtBetween(UUID tenantId, LocalDate start, LocalDate end);
    List<FinancialTransaction> findOverdue(UUID tenantId, LocalDate now);
    BigDecimal sumByTenantIdAndType(UUID tenantId, TransactionType type);
    BigDecimal sumByTenantIdAndTypeAndStatus(UUID tenantId, TransactionType type, TransactionStatus status);
    BigDecimal sumByTenantIdAndTypeAndStatusAndDueDateBetween(UUID tenantId, TransactionType type, TransactionStatus status, LocalDate start, LocalDate end);
    long countByTenantIdAndStatus(UUID tenantId, TransactionStatus status);
    void deleteById(UUID id);
}
