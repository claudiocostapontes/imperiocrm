package br.com.imperiosites.crm.infrastructure.persistence.repository;

import br.com.imperiosites.crm.infrastructure.persistence.entity.PersonEntity;
import br.com.imperiosites.crm.shared.enums.PersonStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface PersonJpaRepository extends JpaRepository<PersonEntity, UUID> {

    List<PersonEntity> findByTenantId(UUID tenantId);

    List<PersonEntity> findByCompanyId(UUID companyId);

    List<PersonEntity> findByTenantIdAndStatus(UUID tenantId, PersonStatus status);

    long countByTenantId(UUID tenantId);
}
