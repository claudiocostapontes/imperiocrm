package br.com.imperiosites.crm.infrastructure.persistence.repository;

import br.com.imperiosites.crm.core.domain.entity.DealActivity;
import br.com.imperiosites.crm.core.domain.repository.DealActivityRepository;
import br.com.imperiosites.crm.infrastructure.persistence.entity.DealActivityEntity;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
public class DealActivityRepositoryAdapter implements DealActivityRepository {

    private final DealActivityJpaRepository jpaRepository;

    public DealActivityRepositoryAdapter(DealActivityJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public DealActivity save(DealActivity activity) {
        return jpaRepository.save(new DealActivityEntity(activity)).toDomain();
    }

    @Override
    public List<DealActivity> findByDealIdOrderByCreatedAtDesc(UUID dealId) {
        return jpaRepository.findByDealIdOrderByCreatedAtDesc(dealId).stream()
                .map(DealActivityEntity::toDomain)
                .toList();
    }

    @Override
    public void deleteByDealId(UUID dealId) {
        jpaRepository.deleteByDealId(dealId);
    }
}
