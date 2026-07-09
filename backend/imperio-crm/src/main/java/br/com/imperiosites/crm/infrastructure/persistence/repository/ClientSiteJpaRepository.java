package br.com.imperiosites.crm.infrastructure.persistence.repository;

import br.com.imperiosites.crm.infrastructure.persistence.entity.ClientSiteEntity;
import br.com.imperiosites.crm.shared.enums.SiteStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ClientSiteJpaRepository extends JpaRepository<ClientSiteEntity, UUID> {

    List<ClientSiteEntity> findByTenantIdOrderByCreatedAtDesc(UUID tenantId);

    List<ClientSiteEntity> findByTenantIdAndCompanyIdOrderByCreatedAtDesc(UUID tenantId, UUID companyId);

    Optional<ClientSiteEntity> findByDomain(String domain);

    List<ClientSiteEntity> findByTenantIdAndStatusOrderByCreatedAtDesc(UUID tenantId, SiteStatus status);

    long countByTenantId(UUID tenantId);

    @Query("SELECT COUNT(c) FROM ClientSiteEntity c WHERE c.tenantId = :tenantId AND c.sslExpiresAt IS NOT NULL AND c.sslExpiresAt BETWEEN :now AND :threshold")
    long countByTenantIdWhereSslExpiringSoon(@Param("tenantId") UUID tenantId, @Param("now") LocalDateTime now, @Param("threshold") LocalDateTime threshold);

    @Query("SELECT COUNT(c) FROM ClientSiteEntity c WHERE c.tenantId = :tenantId AND c.domainExpiresAt IS NOT NULL AND c.domainExpiresAt BETWEEN :now AND :threshold")
    long countByTenantIdWhereDomainExpiringSoon(@Param("tenantId") UUID tenantId, @Param("now") LocalDateTime now, @Param("threshold") LocalDateTime threshold);
}
