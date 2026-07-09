package br.com.imperiosites.crm.infrastructure.web.dto.request;

import br.com.imperiosites.crm.shared.enums.ProposalStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public final class ProposalRequest {

    private ProposalRequest() {}

    public record CreateProposalRequest(
            @NotBlank String title,
            String description,
            UUID companyId,
            UUID personId,
            UUID dealId,
            LocalDate validUntil,
            List<CreateProposalItem> items
    ) {}

    public record CreateProposalItem(
            @NotBlank String description,
            @Positive BigDecimal quantity,
            @Positive BigDecimal unitPrice
    ) {}

    public record UpdateProposalStatusRequest(
            ProposalStatus status
    ) {}
}
