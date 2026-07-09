package br.com.imperiosites.crm.infrastructure.persistence.repository;

import br.com.imperiosites.crm.infrastructure.persistence.entity.FinancialAccountEntity;
import br.com.imperiosites.crm.shared.enums.FinancialAccountType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface FinancialAccountJpaRepository extends JpaRepository<FinancialAccountEntity, UUID> {

    List<FinancialAccountEntity> findByTenantId(UUID tenantId);

    List<FinancialAccountEntity> findByTenantIdAndType(UUID tenantId, FinancialAccountType type);
}
