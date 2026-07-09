package br.com.imperiosites.crm.core.domain.repository;

import br.com.imperiosites.crm.core.domain.entity.EmailTemplate;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EmailTemplateRepository {
    EmailTemplate save(EmailTemplate template);
    Optional<EmailTemplate> findById(UUID id);
    List<EmailTemplate> findByTenantId(UUID tenantId);
    List<EmailTemplate> findByTenantIdAndCategory(UUID tenantId, String category);
    void deleteById(UUID id);
}
