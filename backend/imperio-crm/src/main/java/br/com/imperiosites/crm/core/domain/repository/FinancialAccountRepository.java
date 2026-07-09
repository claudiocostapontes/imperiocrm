package br.com.imperiosites.crm.core.domain.repository;

import br.com.imperiosites.crm.core.domain.entity.FinancialAccount;
import br.com.imperiosites.crm.shared.enums.FinancialAccountType;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface FinancialAccountRepository {
    FinancialAccount save(FinancialAccount account);
    Optional<FinancialAccount> findById(UUID id);
    List<FinancialAccount> findByTenantId(UUID tenantId);
    List<FinancialAccount> findByTenantIdAndType(UUID tenantId, FinancialAccountType type);
    void deleteById(UUID id);
}
