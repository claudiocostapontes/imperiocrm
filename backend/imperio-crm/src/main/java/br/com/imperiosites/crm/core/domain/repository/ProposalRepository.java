package br.com.imperiosites.crm.core.domain.repository;

import br.com.imperiosites.crm.core.domain.entity.Proposal;
import br.com.imperiosites.crm.shared.enums.ProposalStatus;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProposalRepository {
    Proposal save(Proposal proposal);
    Optional<Proposal> findById(UUID id);
    List<Proposal> findByTenantId(UUID tenantId);
    List<Proposal> findByTenantIdAndStatus(UUID tenantId, ProposalStatus status);
    List<Proposal> findByTenantIdAndCreatedAtBetween(UUID tenantId, LocalDateTime start, LocalDateTime end);
    void deleteById(UUID id);
}
