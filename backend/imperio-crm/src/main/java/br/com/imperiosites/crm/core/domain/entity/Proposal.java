package br.com.imperiosites.crm.core.domain.entity;

import br.com.imperiosites.crm.shared.enums.ProposalStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public record Proposal(
        UUID id,
        UUID tenantId,
        UUID dealId,
        UUID companyId,
        UUID personId,
        String title,
        String description,
        BigDecimal totalValue,
        ProposalStatus status,
        LocalDate validUntil,
        String pdfUrl,
        UUID createdBy,
        List<ProposalItem> items,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public Proposal {
        if (tenantId == null) throw new IllegalArgumentException("tenantId cannot be null");
        if (title == null || title.isBlank()) throw new IllegalArgumentException("title cannot be blank");
        if (totalValue == null) totalValue = BigDecimal.ZERO;
        if (status == null) status = ProposalStatus.DRAFT;
        if (items == null) items = List.of();
        if (createdAt == null) createdAt = LocalDateTime.now();
        if (updatedAt == null) updatedAt = LocalDateTime.now();
    }

    public BigDecimal calculatedTotal() {
        return items.stream()
                .map(ProposalItem::total)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public List<ProposalItem> items() {
        return Collections.unmodifiableList(items);
    }
}
