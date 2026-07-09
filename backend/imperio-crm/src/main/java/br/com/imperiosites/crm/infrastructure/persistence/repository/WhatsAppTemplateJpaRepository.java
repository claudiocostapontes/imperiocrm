package br.com.imperiosites.crm.infrastructure.persistence.repository;

import br.com.imperiosites.crm.infrastructure.persistence.entity.WhatsAppTemplateEntity;
import br.com.imperiosites.crm.core.domain.entity.WhatsAppTemplate.TemplateStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface WhatsAppTemplateJpaRepository extends JpaRepository<WhatsAppTemplateEntity, UUID> {
    List<WhatsAppTemplateEntity> findByTenantId(UUID tenantId);
    List<WhatsAppTemplateEntity> findByStatus(TemplateStatus status);
}
