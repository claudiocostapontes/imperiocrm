package br.com.imperiosites.crm.core.domain.repository;

import br.com.imperiosites.crm.core.domain.entity.Subscription;
import br.com.imperiosites.crm.shared.enums.SubscriptionStatus;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SubscriptionRepository {
    Subscription save(Subscription subscription);
    Optional<Subscription> findById(UUID id);
    List<Subscription> findByTenantId(UUID tenantId);
    List<Subscription> findByTenantIdAndStatus(UUID tenantId, SubscriptionStatus status);
    void deleteById(UUID id);
}
