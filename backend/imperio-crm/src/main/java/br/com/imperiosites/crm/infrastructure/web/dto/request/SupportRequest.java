package br.com.imperiosites.crm.infrastructure.web.dto.request;

import br.com.imperiosites.crm.shared.enums.TicketPriority;
import jakarta.validation.constraints.NotBlank;

import java.util.UUID;

public final class SupportRequest {

    private SupportRequest() {}

    public record CreateTicketRequest(
            @NotBlank String title,
            String description,
            TicketPriority priority,
            String category,
            UUID companyId,
            UUID clientSiteId
    ) {}

    public record UpdateTicketRequest(
            String title,
            String description,
            TicketPriority priority,
            String category,
            UUID assignedTo
    ) {}

    public record AddCommentRequest(
            @NotBlank String content,
            boolean isInternal
    ) {}

    public record AssignRequest(
            UUID userId
    ) {}

    public record StatusRequest(
            @NotBlank String status
    ) {}
}
