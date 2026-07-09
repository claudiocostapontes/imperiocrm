package br.com.imperiosites.crm.infrastructure.persistence.repository;

import br.com.imperiosites.crm.infrastructure.persistence.entity.ContractEntity;
import br.com.imperiosites.crm.shared.enums.ContractStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ContractJpaRepository extends JpaRepository<ContractEntity, UUID> {

    List<ContractEntity> findByTenantIdOrderByCreatedAtDesc(UUID tenantId);

    List<ContractEntity> findByTenantIdAndStatusOrderByCreatedAtDesc(UUID tenantId, ContractStatus status);

    Optional<ContractEntity> findByProposalId(UUID proposalId);
}
