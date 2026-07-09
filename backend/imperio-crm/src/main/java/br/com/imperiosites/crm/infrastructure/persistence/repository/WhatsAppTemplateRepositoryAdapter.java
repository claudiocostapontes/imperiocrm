package br.com.imperiosites.crm.infrastructure.persistence.repository;

import br.com.imperiosites.crm.core.domain.entity.WhatsAppTemplate;
import br.com.imperiosites.crm.core.domain.entity.WhatsAppTemplate.TemplateStatus;
import br.com.imperiosites.crm.core.domain.repository.WhatsAppTemplateRepository;
import br.com.imperiosites.crm.infrastructure.persistence.entity.WhatsAppTemplateEntity;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
public class WhatsAppTemplateRepositoryAdapter implements WhatsAppTemplateRepository {

    private final WhatsAppTemplateJpaRepository jpaRepository;

    public WhatsAppTemplateRepositoryAdapter(WhatsAppTemplateJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public WhatsAppTemplate save(WhatsAppTemplate template) {
        return jpaRepository.save(new WhatsAppTemplateEntity(template)).toDomain();
    }

    @Override
    public List<WhatsAppTemplate> findByTenantId(UUID tenantId) {
        return jpaRepository.findByTenantId(tenantId).stream()
                .map(WhatsAppTemplateEntity::toDomain)
                .toList();
    }

    @Override
    public List<WhatsAppTemplate> findByStatus(TemplateStatus status) {
        return jpaRepository.findByStatus(status).stream()
                .map(WhatsAppTemplateEntity::toDomain)
                .toList();
    }
}
