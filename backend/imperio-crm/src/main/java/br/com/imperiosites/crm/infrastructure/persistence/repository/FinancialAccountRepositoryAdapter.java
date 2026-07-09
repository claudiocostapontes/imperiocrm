package br.com.imperiosites.crm.infrastructure.persistence.repository;

import br.com.imperiosites.crm.core.domain.entity.FinancialAccount;
import br.com.imperiosites.crm.core.domain.repository.FinancialAccountRepository;
import br.com.imperiosites.crm.infrastructure.persistence.entity.FinancialAccountEntity;
import br.com.imperiosites.crm.shared.enums.FinancialAccountType;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class FinancialAccountRepositoryAdapter implements FinancialAccountRepository {

    private final FinancialAccountJpaRepository jpaRepository;

    public FinancialAccountRepositoryAdapter(FinancialAccountJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public FinancialAccount save(FinancialAccount account) {
        return jpaRepository.save(new FinancialAccountEntity(account)).toDomain();
    }

    @Override
    public Optional<FinancialAccount> findById(UUID id) {
        return jpaRepository.findById(id).map(FinancialAccountEntity::toDomain);
    }

    @Override
    public List<FinancialAccount> findByTenantId(UUID tenantId) {
        return jpaRepository.findByTenantId(tenantId).stream().map(FinancialAccountEntity::toDomain).toList();
    }

    @Override
    public List<FinancialAccount> findByTenantIdAndType(UUID tenantId, FinancialAccountType type) {
        return jpaRepository.findByTenantIdAndType(tenantId, type).stream().map(FinancialAccountEntity::toDomain).toList();
    }

    @Override
    public void deleteById(UUID id) {
        jpaRepository.deleteById(id);
    }
}
