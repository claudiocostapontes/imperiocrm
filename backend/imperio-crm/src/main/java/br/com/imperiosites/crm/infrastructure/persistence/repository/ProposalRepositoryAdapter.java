package br.com.imperiosites.crm.infrastructure.persistence.repository;

import br.com.imperiosites.crm.core.domain.entity.Proposal;
import br.com.imperiosites.crm.core.domain.repository.ProposalRepository;
import br.com.imperiosites.crm.infrastructure.persistence.entity.ProposalEntity;
import br.com.imperiosites.crm.shared.enums.ProposalStatus;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class ProposalRepositoryAdapter implements ProposalRepository {

    private final ProposalJpaRepository jpaRepository;

    public ProposalRepositoryAdapter(ProposalJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Proposal save(Proposal proposal) {
        return jpaRepository.save(new ProposalEntity(proposal)).toDomain();
    }

    @Override
    public Optional<Proposal> findById(UUID id) {
        return jpaRepository.findById(id).map(ProposalEntity::toDomain);
    }

    @Override
    public List<Proposal> findByTenantId(UUID tenantId) {
        return jpaRepository.findByTenantIdOrderByCreatedAtDesc(tenantId).stream()
                .map(ProposalEntity::toDomain)
                .toList();
    }

    @Override
    public List<Proposal> findByTenantIdAndStatus(UUID tenantId, ProposalStatus status) {
        return jpaRepository.findByTenantIdAndStatusOrderByCreatedAtDesc(tenantId, status).stream()
                .map(ProposalEntity::toDomain)
                .toList();
    }

    @Override
    public List<Proposal> findByTenantIdAndCreatedAtBetween(UUID tenantId, LocalDateTime start, LocalDateTime end) {
        return jpaRepository.findByTenantIdAndCreatedAtBetweenOrderByCreatedAtDesc(tenantId, start, end).stream()
                .map(ProposalEntity::toDomain)
                .toList();
    }

    @Override
    public void deleteById(UUID id) {
        jpaRepository.deleteById(id);
    }
}
