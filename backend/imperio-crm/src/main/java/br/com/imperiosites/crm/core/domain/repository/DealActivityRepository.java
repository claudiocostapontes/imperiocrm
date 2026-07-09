package br.com.imperiosites.crm.core.domain.repository;

import br.com.imperiosites.crm.core.domain.entity.DealActivity;

import java.util.List;
import java.util.UUID;

public interface DealActivityRepository {
    DealActivity save(DealActivity activity);
    List<DealActivity> findByDealIdOrderByCreatedAtDesc(UUID dealId);
    void deleteByDealId(UUID dealId);
}
