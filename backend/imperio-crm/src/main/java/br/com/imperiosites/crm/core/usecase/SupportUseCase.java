package br.com.imperiosites.crm.core.usecase;

import br.com.imperiosites.crm.core.domain.entity.SupportTicket;
import br.com.imperiosites.crm.core.domain.entity.TicketComment;
import br.com.imperiosites.crm.core.domain.repository.SupportTicketRepository;
import br.com.imperiosites.crm.core.domain.repository.TicketCommentRepository;
import br.com.imperiosites.crm.infrastructure.multitenant.TenantContext;
import br.com.imperiosites.crm.infrastructure.web.dto.request.SupportRequest.AddCommentRequest;
import br.com.imperiosites.crm.infrastructure.web.dto.request.SupportRequest.CreateTicketRequest;
import br.com.imperiosites.crm.infrastructure.web.dto.request.SupportRequest.UpdateTicketRequest;
import br.com.imperiosites.crm.infrastructure.web.dto.response.SupportResponse.SlaReportResponse;
import br.com.imperiosites.crm.infrastructure.web.dto.response.SupportResponse.SupportDashboardResponse;
import br.com.imperiosites.crm.shared.enums.TicketPriority;
import br.com.imperiosites.crm.shared.enums.TicketStatus;
import br.com.imperiosites.crm.shared.exception.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class SupportUseCase {

    private final SupportTicketRepository ticketRepository;
    private final TicketCommentRepository commentRepository;

    public SupportUseCase(SupportTicketRepository ticketRepository,
                          TicketCommentRepository commentRepository) {
        this.ticketRepository = ticketRepository;
        this.commentRepository = commentRepository;
    }

    public SupportTicket createTicket(CreateTicketRequest request) {
        var tenantId = getTenantId();
        var ticket = new SupportTicket(
                UUID.randomUUID(), tenantId, request.companyId(), request.clientSiteId(),
                null, request.title(), request.description(),
                request.priority() != null ? request.priority() : TicketPriority.MEDIUM,
                TicketStatus.OPEN, request.category(), null, null,
                LocalDateTime.now(), LocalDateTime.now());
        return ticketRepository.save(ticket);
    }

    public SupportTicket updateTicket(UUID id, UpdateTicketRequest request) {
        var ticket = getTicketOrThrow(id);
        var updated = new SupportTicket(
                ticket.id(), ticket.tenantId(), ticket.companyId(), ticket.clientSiteId(),
                request.assignedTo() != null ? request.assignedTo() : ticket.assignedTo(),
                request.title() != null ? request.title() : ticket.title(),
                request.description() != null ? request.description() : ticket.description(),
                request.priority() != null ? request.priority() : ticket.priority(),
                ticket.status(), request.category() != null ? request.category() : ticket.category(),
                ticket.slaDeadline(), ticket.resolvedAt(), ticket.createdAt(), LocalDateTime.now());
        return ticketRepository.save(updated);
    }

    public SupportTicket assignTicket(UUID id, UUID userId) {
        var ticket = getTicketOrThrow(id);
        return ticketRepository.save(ticket.assignTo(userId));
    }

    public SupportTicket changeStatus(UUID id, TicketStatus status) {
        var ticket = getTicketOrThrow(id);
        return ticketRepository.save(ticket.changeStatus(status));
    }

    public TicketComment addComment(UUID ticketId, String content, boolean isInternal) {
        var ticket = getTicketOrThrow(ticketId);
        var tenantId = getTenantId();
        var comment = new TicketComment(
                UUID.randomUUID(), ticketId, tenantId, content, isInternal, LocalDateTime.now());
        return commentRepository.save(comment);
    }

    @Transactional(readOnly = true)
    public List<SupportTicket> getTickets(TicketStatus status, TicketPriority priority, UUID assignedTo) {
        var tenantId = getTenantId();
        if (status != null) {
            return ticketRepository.findByTenantIdAndStatus(tenantId, status);
        }
        if (priority != null) {
            return ticketRepository.findByTenantIdAndPriority(tenantId, priority);
        }
        if (assignedTo != null) {
            return ticketRepository.findByTenantIdAndAssignedTo(tenantId, assignedTo);
        }
        return ticketRepository.findByTenantId(tenantId);
    }

    @Transactional(readOnly = true)
    public SupportTicket getTicketById(UUID id) {
        return getTicketOrThrow(id);
    }

    @Transactional(readOnly = true)
    public List<TicketComment> getCommentsByTicketId(UUID ticketId) {
        return commentRepository.findByTicketId(ticketId);
    }

    @Transactional(readOnly = true)
    public SupportDashboardResponse getDashboard() {
        var tenantId = getTenantId();
        var now = LocalDateTime.now();
        var startOfMonth = now.withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0).withNano(0);

        var totalOpen = ticketRepository.countByTenantIdAndStatus(tenantId, TicketStatus.OPEN);
        var inProgress = ticketRepository.countByTenantIdAndStatus(tenantId, TicketStatus.IN_PROGRESS);
        var waitingClient = ticketRepository.countByTenantIdAndStatus(tenantId, TicketStatus.WAITING_CLIENT);
        var resolvedThisMonth = ticketRepository.countByTenantIdAndResolvedAtBetween(tenantId, startOfMonth, now);

        var excluded = List.of(TicketStatus.RESOLVED, TicketStatus.CLOSED);
        var slaBreached = ticketRepository.countByTenantIdAndSlaDeadlineBeforeAndStatusNotIn(tenantId, now, excluded);

        var totalWithSla = ticketRepository.countByTenantIdAndCreatedAtBetween(tenantId, startOfMonth.minusMonths(1), now);
        var slaCompliance = totalWithSla > 0
                ? ((double) (totalWithSla - slaBreached) / totalWithSla) * 100.0
                : 100.0;

        var byPriority = new HashMap<TicketPriority, Long>();
        for (var p : TicketPriority.values()) {
            byPriority.put(p, ticketRepository.countByTenantIdAndPriority(tenantId, p));
        }

        return new SupportDashboardResponse(totalOpen, inProgress, waitingClient,
                resolvedThisMonth, slaBreached, slaCompliance, byPriority);
    }

    @Transactional(readOnly = true)
    public SlaReportResponse getSlaReport() {
        var tenantId = getTenantId();
        var now = LocalDateTime.now();
        var from = now.minusMonths(1);

        var total = ticketRepository.countByTenantIdAndCreatedAtBetween(tenantId, from, now);
        var excluded = List.of(TicketStatus.RESOLVED, TicketStatus.CLOSED);
        var breached = ticketRepository.countByTenantIdAndSlaDeadlineBeforeAndStatusNotIn(tenantId, now, excluded);
        var compliant = total - breached;
        var percentage = total > 0 ? ((double) compliant / total) * 100.0 : 100.0;

        return new SlaReportResponse(total, compliant, breached, percentage);
    }

    private SupportTicket getTicketOrThrow(UUID id) {
        return ticketRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("SupportTicket", id));
    }

    private UUID getTenantId() {
        var tid = TenantContext.getTenantId();
        if (tid == null) throw new NotFoundException("Tenant context not found");
        return UUID.fromString(String.valueOf(tid));
    }
}
