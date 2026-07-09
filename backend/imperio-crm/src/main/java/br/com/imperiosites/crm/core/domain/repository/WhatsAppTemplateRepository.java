package br.com.imperiosites.crm.core.domain.repository;

import br.com.imperiosites.crm.core.domain.entity.WhatsAppTemplate;
import br.com.imperiosites.crm.core.domain.entity.WhatsAppTemplate.TemplateStatus;

import java.util.List;
import java.util.UUID;

public interface WhatsAppTemplateRepository {
    WhatsAppTemplate save(WhatsAppTemplate template);
    List<WhatsAppTemplate> findByTenantId(UUID tenantId);
    List<WhatsAppTemplate> findByStatus(TemplateStatus status);
}
