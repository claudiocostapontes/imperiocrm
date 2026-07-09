package br.com.imperiosites.crm.infrastructure.persistence.repository;

import br.com.imperiosites.crm.core.domain.entity.EmailTemplate;
import br.com.imperiosites.crm.core.domain.repository.EmailTemplateRepository;
import br.com.imperiosites.crm.infrastructure.persistence.entity.EmailTemplateEntity;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class EmailTemplateRepositoryAdapter implements EmailTemplateRepository {

    private final EmailTemplateJpaRepository jpaRepository;

    public EmailTemplateRepositoryAdapter(EmailTemplateJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public EmailTemplate save(EmailTemplate template) {
        return jpaRepository.save(new EmailTemplateEntity(template)).toDomain();
    }

    @Override
    public Optional<EmailTemplate> findById(UUID id) {
        return jpaRepository.findById(id).map(EmailTemplateEntity::toDomain);
    }

    @Override
    public List<EmailTemplate> findByTenantId(UUID tenantId) {
        return jpaRepository.findByTenantIdOrderByCreatedAtDesc(tenantId).stream()
                .map(EmailTemplateEntity::toDomain)
                .toList();
    }

    @Override
    public List<EmailTemplate> findByTenantIdAndCategory(UUID tenantId, String category) {
        return jpaRepository.findByTenantIdAndCategoryOrderByCreatedAtDesc(tenantId, category).stream()
                .map(EmailTemplateEntity::toDomain)
                .toList();
    }

    @Override
    public void deleteById(UUID id) {
        jpaRepository.deleteById(id);
    }
}
