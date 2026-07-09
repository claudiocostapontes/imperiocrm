package br.com.imperiosites.crm.infrastructure.persistence.repository;

import br.com.imperiosites.crm.infrastructure.persistence.entity.AiConversationEntity;
import br.com.imperiosites.crm.shared.enums.AgentType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface AiConversationJpaRepository extends JpaRepository<AiConversationEntity, UUID> {

    @Query("SELECT c FROM AiConversationEntity c WHERE c.tenantId = :tenantId " +
           "AND (:userId IS NULL OR c.userId = :userId) ORDER BY c.createdAt DESC")
    List<AiConversationEntity> findByTenantIdAndUserId(
            @Param("tenantId") UUID tenantId,
            @Param("userId") UUID userId,
            Pageable pageable);

    List<AiConversationEntity> findByTenantIdAndAgentType(UUID tenantId, AgentType type, Pageable pageable);

    long countByTenantId(UUID tenantId);
}
