package br.com.imperiosites.crm.infrastructure.persistence.repository;

import br.com.imperiosites.crm.infrastructure.persistence.entity.EmailTemplateEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface EmailTemplateJpaRepository extends JpaRepository<EmailTemplateEntity, UUID> {

    List<EmailTemplateEntity> findByNameContainingIgnoreCaseAndTenantId(String name, UUID tenantId);

    List<EmailTemplateEntity> findByTenantIdAndCategoryOrderByCreatedAtDesc(UUID tenantId, String category);

    List<EmailTemplateEntity> findByTenantIdOrderByCreatedAtDesc(UUID tenantId);
}
