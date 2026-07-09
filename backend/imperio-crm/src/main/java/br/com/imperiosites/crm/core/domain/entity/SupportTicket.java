package br.com.imperiosites.crm.core.domain.entity;

import br.com.imperiosites.crm.shared.enums.TicketPriority;
import br.com.imperiosites.crm.shared.enums.TicketStatus;

import java.time.LocalDateTime;
import java.util.UUID;

public record SupportTicket(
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
        LocalDateTime updatedAt
) {
    public SupportTicket {
        if (tenantId == null) throw new IllegalArgumentException("tenantId cannot be null");
        if (title == null || title.isBlank()) throw new IllegalArgumentException("title cannot be blank");
        if (priority == null) priority = TicketPriority.MEDIUM;
        if (status == null) status = TicketStatus.OPEN;
        if (createdAt == null) createdAt = LocalDateTime.now();
        if (updatedAt == null) updatedAt = LocalDateTime.now();
    }

    public boolean isSlaBreached() {
        return slaDeadline != null && LocalDateTime.now().isAfter(slaDeadline)
                && status != TicketStatus.RESOLVED && status != TicketStatus.CLOSED;
    }

    public SupportTicket assignTo(UUID userId) {
        if (userId == null) throw new IllegalArgumentException("userId cannot be null");
        return new SupportTicket(id, tenantId, companyId, clientSiteId, userId, title, description,
                priority, status, category, slaDeadline, resolvedAt, createdAt, LocalDateTime.now());
    }

    public SupportTicket changeStatus(TicketStatus newStatus) {
        if (newStatus == null) throw new IllegalArgumentException("status cannot be null");
        var resolved = newStatus == TicketStatus.RESOLVED ? LocalDateTime.now() : resolvedAt;
        return new SupportTicket(id, tenantId, companyId, clientSiteId, assignedTo, title, description,
                priority, newStatus, category, slaDeadline, resolved, createdAt, LocalDateTime.now());
    }
}
