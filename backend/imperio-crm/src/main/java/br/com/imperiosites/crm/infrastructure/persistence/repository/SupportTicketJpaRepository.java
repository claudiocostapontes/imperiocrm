package br.com.imperiosites.crm.infrastructure.persistence.repository;

import br.com.imperiosites.crm.infrastructure.persistence.entity.SupportTicketEntity;
import br.com.imperiosites.crm.shared.enums.TicketPriority;
import br.com.imperiosites.crm.shared.enums.TicketStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface SupportTicketJpaRepository extends JpaRepository<SupportTicketEntity, UUID> {

    List<SupportTicketEntity> findByTenantIdOrderByCreatedAtDesc(UUID tenantId);

    List<SupportTicketEntity> findByTenantIdAndStatusOrderByCreatedAtDesc(UUID tenantId, TicketStatus status);

    List<SupportTicketEntity> findByTenantIdAndPriorityOrderByCreatedAtDesc(UUID tenantId, TicketPriority priority);

    List<SupportTicketEntity> findByTenantIdAndAssignedToOrderByCreatedAtDesc(UUID tenantId, UUID assignedTo);

    long countByTenantIdAndStatus(UUID tenantId, TicketStatus status);

    long countByTenantIdAndSlaDeadlineBeforeAndStatusNotIn(UUID tenantId, LocalDateTime now, List<TicketStatus> excluded);

    long countByTenantIdAndPriority(UUID tenantId, TicketPriority priority);

    long countByTenantIdAndCreatedAtBetween(UUID tenantId, LocalDateTime start, LocalDateTime end);

    long countByTenantIdAndResolvedAtBetween(UUID tenantId, LocalDateTime start, LocalDateTime end);
}
