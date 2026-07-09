package br.com.imperiosites.crm.infrastructure.persistence.repository;

import br.com.imperiosites.crm.core.domain.entity.Subscription;
import br.com.imperiosites.crm.core.domain.repository.SubscriptionRepository;
import br.com.imperiosites.crm.infrastructure.persistence.entity.SubscriptionEntity;
import br.com.imperiosites.crm.shared.enums.SubscriptionStatus;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class SubscriptionRepositoryAdapter implements SubscriptionRepository {

    private final SubscriptionJpaRepository jpaRepository;

    public SubscriptionRepositoryAdapter(SubscriptionJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Subscription save(Subscription subscription) {
        return jpaRepository.save(new SubscriptionEntity(subscription)).toDomain();
    }

    @Override
    public Optional<Subscription> findById(UUID id) {
        return jpaRepository.findById(id).map(SubscriptionEntity::toDomain);
    }

    @Override
    public List<Subscription> findByTenantId(UUID tenantId) {
        return jpaRepository.findByTenantId(tenantId).stream().map(SubscriptionEntity::toDomain).toList();
    }

    @Override
    public List<Subscription> findByTenantIdAndStatus(UUID tenantId, SubscriptionStatus status) {
        return jpaRepository.findByTenantIdAndStatus(tenantId, status).stream().map(SubscriptionEntity::toDomain).toList();
    }

    @Override
    public void deleteById(UUID id) {
        jpaRepository.deleteById(id);
    }
}
