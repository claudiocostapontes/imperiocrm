package br.com.imperiosites.crm.infrastructure.persistence.repository;

import br.com.imperiosites.crm.infrastructure.persistence.entity.SubscriptionEntity;
import br.com.imperiosites.crm.shared.enums.SubscriptionStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface SubscriptionJpaRepository extends JpaRepository<SubscriptionEntity, UUID> {

    List<SubscriptionEntity> findByTenantId(UUID tenantId);

    List<SubscriptionEntity> findByTenantIdAndStatus(UUID tenantId, SubscriptionStatus status);
}
