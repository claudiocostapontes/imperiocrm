package br.com.imperiosites.crm.infrastructure.web.dto.response;

import br.com.imperiosites.crm.core.domain.entity.SupportTicket;
import br.com.imperiosites.crm.core.domain.entity.TicketComment;
import br.com.imperiosites.crm.shared.enums.TicketPriority;
import br.com.imperiosites.crm.shared.enums.TicketStatus;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class SupportResponse {

    private SupportResponse() {}

    public record TicketResponse(
            UUID id,
            UUID tenantId,
            UUID companyId,
            UUID clientSiteId,
            UUID assignedTo,
            String title,
            String description,
            TicketPriority priority,
            TicketStatus status,
            String category,
            LocalDateTime slaDeadline,
            LocalDateTime resolvedAt,
            LocalDateTime createdAt,
            LocalDateTime updatedAt,
            boolean slaBreached,
            List<TicketCommentResponse> comments
    ) {
        public static TicketResponse from(SupportTicket t) {
            return new TicketResponse(
                    t.id(), t.tenantId(), t.companyId(), t.clientSiteId(), t.assignedTo(),
                    t.title(), t.description(), t.priority(), t.status(), t.category(),
                    t.slaDeadline(), t.resolvedAt(), t.createdAt(), t.updatedAt(),
                    t.isSlaBreached(), List.of());
        }

        public static TicketResponse withComments(SupportTicket t, List<TicketComment> comments) {
            return new TicketResponse(
                    t.id(), t.tenantId(), t.companyId(), t.clientSiteId(), t.assignedTo(),
                    t.title(), t.description(), t.priority(), t.status(), t.category(),
                    t.slaDeadline(), t.resolvedAt(), t.createdAt(), t.updatedAt(),
                    t.isSlaBreached(),
                    comments.stream().map(TicketCommentResponse::from).toList());
        }
    }

    public record TicketCommentResponse(
            UUID id,
            UUID ticketId,
            UUID userId,
            String content,
            boolean isInternal,
            LocalDateTime createdAt
    ) {
        public static TicketCommentResponse from(TicketComment c) {
            return new TicketCommentResponse(
                    c.id(), c.ticketId(), c.userId(), c.content(), c.isInternal(), c.createdAt());
        }
    }

    public record SupportDashboardResponse(
            long totalOpen,
            long inProgress,
            long waitingClient,
            long resolvedThisMonth,
            long slaBreached,
            double slaCompliance,
            Map<TicketPriority, Long> byPriority
    ) {}

    public record SlaReportResponse(
            long totalTickets,
            long slaCompliant,
            long slaBreached,
            double compliancePercentage
    ) {}
}
