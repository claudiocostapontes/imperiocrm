package br.com.imperiosites.crm.infrastructure.persistence.repository;

import br.com.imperiosites.crm.core.domain.entity.SupportTicket;
import br.com.imperiosites.crm.core.domain.repository.SupportTicketRepository;
import br.com.imperiosites.crm.infrastructure.persistence.entity.SupportTicketEntity;
import br.com.imperiosites.crm.shared.enums.TicketPriority;
import br.com.imperiosites.crm.shared.enums.TicketStatus;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class SupportTicketRepositoryAdapter implements SupportTicketRepository {

    private final SupportTicketJpaRepository jpaRepository;

    public SupportTicketRepositoryAdapter(SupportTicketJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public SupportTicket save(SupportTicket ticket) {
        return jpaRepository.save(new SupportTicketEntity(ticket)).toDomain();
    }

    @Override
    public Optional<SupportTicket> findById(UUID id) {
        return jpaRepository.findById(id).map(SupportTicketEntity::toDomain);
    }

    @Override
    public List<SupportTicket> findByTenantId(UUID tenantId) {
        return jpaRepository.findByTenantIdOrderByCreatedAtDesc(tenantId).stream()
                .map(SupportTicketEntity::toDomain)
                .toList();
    }

    @Override
    public List<SupportTicket> findByTenantIdAndStatus(UUID tenantId, TicketStatus status) {
        return jpaRepository.findByTenantIdAndStatusOrderByCreatedAtDesc(tenantId, status).stream()
                .map(SupportTicketEntity::toDomain)
                .toList();
    }

    @Override
    public List<SupportTicket> findByTenantIdAndPriority(UUID tenantId, TicketPriority priority) {
        return jpaRepository.findByTenantIdAndPriorityOrderByCreatedAtDesc(tenantId, priority).stream()
                .map(SupportTicketEntity::toDomain)
                .toList();
    }

    @Override
    public List<SupportTicket> findByTenantIdAndAssignedTo(UUID tenantId, UUID assignedTo) {
        return jpaRepository.findByTenantIdAndAssignedToOrderByCreatedAtDesc(tenantId, assignedTo).stream()
                .map(SupportTicketEntity::toDomain)
                .toList();
    }

    @Override
    public long countByTenantIdAndStatus(UUID tenantId, TicketStatus status) {
        return jpaRepository.countByTenantIdAndStatus(tenantId, status);
    }

    @Override
    public long countByTenantIdAndSlaDeadlineBeforeAndStatusNotIn(UUID tenantId, LocalDateTime now, List<TicketStatus> excluded) {
        return jpaRepository.countByTenantIdAndSlaDeadlineBeforeAndStatusNotIn(tenantId, now, excluded);
    }

    @Override
    public long countByTenantIdAndPriority(UUID tenantId, TicketPriority priority) {
        return jpaRepository.countByTenantIdAndPriority(tenantId, priority);
    }

    @Override
    public long countByTenantIdAndCreatedAtBetween(UUID tenantId, LocalDateTime start, LocalDateTime end) {
        return jpaRepository.countByTenantIdAndCreatedAtBetween(tenantId, start, end);
    }

    @Override
    public long countByTenantIdAndResolvedAtBetween(UUID tenantId, LocalDateTime start, LocalDateTime end) {
        return jpaRepository.countByTenantIdAndResolvedAtBetween(tenantId, start, end);
    }
}
