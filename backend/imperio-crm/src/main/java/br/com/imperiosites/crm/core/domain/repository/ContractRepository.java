package br.com.imperiosites.crm.core.domain.repository;

import br.com.imperiosites.crm.core.domain.entity.Contract;
import br.com.imperiosites.crm.shared.enums.ContractStatus;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ContractRepository {
    Contract save(Contract contract);
    Optional<Contract> findById(UUID id);
    Optional<Contract> findByProposalId(UUID proposalId);
    List<Contract> findByTenantId(UUID tenantId);
    List<Contract> findByTenantIdAndStatus(UUID tenantId, ContractStatus status);
    void deleteById(UUID id);
}
