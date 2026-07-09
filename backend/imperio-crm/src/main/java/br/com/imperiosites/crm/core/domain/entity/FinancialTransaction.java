package br.com.imperiosites.crm.core.domain.entity;

import br.com.imperiosites.crm.shared.enums.TransactionStatus;
import br.com.imperiosites.crm.shared.enums.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public record FinancialTransaction(
        UUID id,
        UUID tenantId,
        UUID accountId,
        UUID dealId,
        String description,
        BigDecimal amount,
        TransactionType type,
        TransactionStatus status,
        LocalDate dueDate,
        LocalDateTime paidAt,
        String paymentMethod,
        String paymentProofUrl,
        boolean recurring,
        String recurringInterval,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public FinancialTransaction {
        if (description == null || description.isBlank()) throw new IllegalArgumentException("description cannot be blank");
        if (amount == null || amount.compareTo(BigDecimal.ZERO) < 0) throw new IllegalArgumentException("amount must be non-negative");
        if (type == null) throw new IllegalArgumentException("type cannot be null");
        if (status == null) status = TransactionStatus.PENDING;
    }

    public FinancialTransaction markPaid(LocalDateTime paidAt, String paymentMethod) {
        return new FinancialTransaction(
                id, tenantId, accountId, dealId, description, amount, type,
                TransactionStatus.PAID, dueDate, paidAt,
                paymentMethod != null ? paymentMethod : this.paymentMethod,
                paymentProofUrl, recurring, recurringInterval, createdAt, LocalDateTime.now()
        );
    }

    public FinancialTransaction cancel() {
        return new FinancialTransaction(
                id, tenantId, accountId, dealId, description, amount, type,
                TransactionStatus.CANCELLED, dueDate, paidAt,
                paymentMethod, paymentProofUrl, recurring, recurringInterval, createdAt, LocalDateTime.now()
        );
    }
}
