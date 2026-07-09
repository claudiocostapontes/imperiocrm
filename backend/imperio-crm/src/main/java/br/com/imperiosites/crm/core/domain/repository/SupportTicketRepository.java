package br.com.imperiosites.crm.core.domain.repository;

import br.com.imperiosites.crm.core.domain.entity.SupportTicket;
import br.com.imperiosites.crm.shared.enums.TicketPriority;
import br.com.imperiosites.crm.shared.enums.TicketStatus;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SupportTicketRepository {
    SupportTicket save(SupportTicket ticket);
    Optional<SupportTicket> findById(UUID id);
    List<SupportTicket> findByTenantId(UUID tenantId);
    List<SupportTicket> findByTenantIdAndStatus(UUID tenantId, TicketStatus status);
    List<SupportTicket> findByTenantIdAndPriority(UUID tenantId, TicketPriority priority);
    List<SupportTicket> findByTenantIdAndAssignedTo(UUID tenantId, UUID assignedTo);
    long countByTenantIdAndStatus(UUID tenantId, TicketStatus status);
    long countByTenantIdAndSlaDeadlineBeforeAndStatusNotIn(UUID tenantId, LocalDateTime now, List<TicketStatus> excluded);
    long countByTenantIdAndPriority(UUID tenantId, TicketPriority priority);
    long countByTenantIdAndCreatedAtBetween(UUID tenantId, LocalDateTime start, LocalDateTime end);
    long countByTenantIdAndResolvedAtBetween(UUID tenantId, LocalDateTime start, LocalDateTime end);
}
