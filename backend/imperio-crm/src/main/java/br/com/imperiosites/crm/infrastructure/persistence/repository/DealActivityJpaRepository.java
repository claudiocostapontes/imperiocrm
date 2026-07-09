package br.com.imperiosites.crm.infrastructure.persistence.repository;

import br.com.imperiosites.crm.infrastructure.persistence.entity.DealActivityEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface DealActivityJpaRepository extends JpaRepository<DealActivityEntity, UUID> {

    List<DealActivityEntity> findByDealIdOrderByCreatedAtDesc(UUID dealId);

    void deleteByDealId(UUID dealId);
}
