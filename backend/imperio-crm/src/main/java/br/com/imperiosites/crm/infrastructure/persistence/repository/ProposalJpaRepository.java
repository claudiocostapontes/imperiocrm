package br.com.imperiosites.crm.infrastructure.persistence.repository;

import br.com.imperiosites.crm.infrastructure.persistence.entity.ProposalEntity;
import br.com.imperiosites.crm.shared.enums.ProposalStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface ProposalJpaRepository extends JpaRepository<ProposalEntity, UUID> {

    List<ProposalEntity> findByTenantIdOrderByCreatedAtDesc(UUID tenantId);

    List<ProposalEntity> findByTenantIdAndStatusOrderByCreatedAtDesc(UUID tenantId, ProposalStatus status);

    List<ProposalEntity> findByTenantIdAndCreatedAtBetweenOrderByCreatedAtDesc(
            UUID tenantId, LocalDateTime start, LocalDateTime end);
}
