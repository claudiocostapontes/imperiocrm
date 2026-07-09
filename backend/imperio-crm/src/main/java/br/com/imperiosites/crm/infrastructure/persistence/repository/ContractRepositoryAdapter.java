package br.com.imperiosites.crm.infrastructure.persistence.repository;

import br.com.imperiosites.crm.core.domain.entity.Contract;
import br.com.imperiosites.crm.core.domain.repository.ContractRepository;
import br.com.imperiosites.crm.infrastructure.persistence.entity.ContractEntity;
import br.com.imperiosites.crm.shared.enums.ContractStatus;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class ContractRepositoryAdapter implements ContractRepository {

    private final ContractJpaRepository jpaRepository;

    public ContractRepositoryAdapter(ContractJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Contract save(Contract contract) {
        return jpaRepository.save(new ContractEntity(contract)).toDomain();
    }

    @Override
    public Optional<Contract> findById(UUID id) {
        return jpaRepository.findById(id).map(ContractEntity::toDomain);
    }

    @Override
    public Optional<Contract> findByProposalId(UUID proposalId) {
        return jpaRepository.findByProposalId(proposalId).map(ContractEntity::toDomain);
    }

    @Override
    public List<Contract> findByTenantId(UUID tenantId) {
        return jpaRepository.findByTenantIdOrderByCreatedAtDesc(tenantId).stream()
                .map(ContractEntity::toDomain)
                .toList();
    }

    @Override
    public List<Contract> findByTenantIdAndStatus(UUID tenantId, ContractStatus status) {
        return jpaRepository.findByTenantIdAndStatusOrderByCreatedAtDesc(tenantId, status).stream()
                .map(ContractEntity::toDomain)
                .toList();
    }

    @Override
    public void deleteById(UUID id) {
        jpaRepository.deleteById(id);
    }
}
