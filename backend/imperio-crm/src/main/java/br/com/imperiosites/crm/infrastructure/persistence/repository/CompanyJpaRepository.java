package br.com.imperiosites.crm.infrastructure.persistence.repository;

import br.com.imperiosites.crm.infrastructure.persistence.entity.CompanyEntity;
import br.com.imperiosites.crm.shared.enums.CompanyStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CompanyJpaRepository extends JpaRepository<CompanyEntity, UUID> {

    List<CompanyEntity> findByTenantId(UUID tenantId);

    List<CompanyEntity> findByTenantIdAndStatus(UUID tenantId, CompanyStatus status);

    Optional<CompanyEntity> findByDocumentNumber(String documentNumber);

    long countByTenantId(UUID tenantId);
}
