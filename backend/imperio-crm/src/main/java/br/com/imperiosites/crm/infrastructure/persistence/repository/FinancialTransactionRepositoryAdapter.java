package br.com.imperiosites.crm.infrastructure.persistence.repository;

import br.com.imperiosites.crm.core.domain.entity.FinancialTransaction;
import br.com.imperiosites.crm.core.domain.repository.FinancialTransactionRepository;
import br.com.imperiosites.crm.infrastructure.persistence.entity.FinancialTransactionEntity;
import br.com.imperiosites.crm.shared.enums.TransactionStatus;
import br.com.imperiosites.crm.shared.enums.TransactionType;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class FinancialTransactionRepositoryAdapter implements FinancialTransactionRepository {

    private final FinancialTransactionJpaRepository jpaRepository;

    public FinancialTransactionRepositoryAdapter(FinancialTransactionJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public FinancialTransaction save(FinancialTransaction transaction) {
        return jpaRepository.save(new FinancialTransactionEntity(transaction)).toDomain();
    }

    @Override
    public Optional<FinancialTransaction> findById(UUID id) {
        return jpaRepository.findById(id).map(FinancialTransactionEntity::toDomain);
    }

    @Override
    public List<FinancialTransaction> findByTenantId(UUID tenantId) {
        return jpaRepository.findByTenantId(tenantId).stream().map(FinancialTransactionEntity::toDomain).toList();
    }

    @Override
    public List<FinancialTransaction> findByTenantIdAndType(UUID tenantId, TransactionType type) {
        return jpaRepository.findByTenantIdAndType(tenantId, type).stream().map(FinancialTransactionEntity::toDomain).toList();
    }

    @Override
    public List<FinancialTransaction> findByTenantIdAndStatus(UUID tenantId, TransactionStatus status) {
        return jpaRepository.findByTenantIdAndStatus(tenantId, status).stream().map(FinancialTransactionEntity::toDomain).toList();
    }

    @Override
    public List<FinancialTransaction> findByTenantIdAndDueDateBetween(UUID tenantId, LocalDate start, LocalDate end) {
        return jpaRepository.findByTenantIdAndDueDateBetween(tenantId, start, end).stream().map(FinancialTransactionEntity::toDomain).toList();
    }

    @Override
    public List<FinancialTransaction> findByTenantIdAndCreatedAtBetween(UUID tenantId, LocalDate start, LocalDate end) {
        return jpaRepository.findByTenantIdAndCreatedAtBetween(tenantId, start.atStartOfDay(), end.atTime(23, 59, 59)).stream().map(FinancialTransactionEntity::toDomain).toList();
    }

    @Override
    public List<FinancialTransaction> findOverdue(UUID tenantId, LocalDate now) {
        return jpaRepository.findOverdue(tenantId, now).stream().map(FinancialTransactionEntity::toDomain).toList();
    }

    @Override
    public BigDecimal sumByTenantIdAndType(UUID tenantId, TransactionType type) {
        return jpaRepository.sumByTenantIdAndType(tenantId, type);
    }

    @Override
    public BigDecimal sumByTenantIdAndTypeAndStatus(UUID tenantId, TransactionType type, TransactionStatus status) {
        return jpaRepository.sumByTenantIdAndTypeAndStatus(tenantId, type, status);
    }

    @Override
    public BigDecimal sumByTenantIdAndTypeAndStatusAndDueDateBetween(UUID tenantId, TransactionType type, TransactionStatus status, LocalDate start, LocalDate end) {
        return jpaRepository.sumByTenantIdAndTypeAndStatusAndDueDateBetween(tenantId, type, status, start, end);
    }

    @Override
    public long countByTenantIdAndStatus(UUID tenantId, TransactionStatus status) {
        return jpaRepository.countByTenantIdAndStatus(tenantId, status);
    }

    @Override
    public void deleteById(UUID id) {
        jpaRepository.deleteById(id);
    }
}
