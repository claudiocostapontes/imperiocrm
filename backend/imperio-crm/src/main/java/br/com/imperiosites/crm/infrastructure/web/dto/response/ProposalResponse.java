package br.com.imperiosites.crm.infrastructure.web.dto.response;

import br.com.imperiosites.crm.core.domain.entity.Proposal;
import br.com.imperiosites.crm.core.domain.entity.ProposalItem;
import br.com.imperiosites.crm.shared.enums.ProposalStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record ProposalResponse(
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
        List<ProposalItemResponse> items,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static ProposalResponse from(Proposal p) {
        var itemResponses = p.items() != null
                ? p.items().stream().map(ProposalItemResponse::from).toList()
                : List.<ProposalItemResponse>of();
        return new ProposalResponse(
                p.id(), p.tenantId(), p.dealId(), p.companyId(), p.personId(),
                p.title(), p.description(), p.totalValue(), p.status(),
                p.validUntil(), p.pdfUrl(), p.createdBy(), itemResponses,
                p.createdAt(), p.updatedAt());
    }
}

record ProposalItemResponse(
        UUID id,
        UUID proposalId,
        String description,
        BigDecimal quantity,
        BigDecimal unitPrice,
        BigDecimal total,
        LocalDateTime createdAt
) {
    public static ProposalItemResponse from(ProposalItem item) {
        return new ProposalItemResponse(
                item.id(), item.proposalId(), item.description(),
                item.quantity(), item.unitPrice(), item.total(), item.createdAt());
    }
}
