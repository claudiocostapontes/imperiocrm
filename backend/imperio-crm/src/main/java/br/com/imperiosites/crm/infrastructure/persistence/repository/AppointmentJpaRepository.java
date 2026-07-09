package br.com.imperiosites.crm.infrastructure.persistence.repository;

import br.com.imperiosites.crm.infrastructure.persistence.entity.AppointmentEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface AppointmentJpaRepository extends JpaRepository<AppointmentEntity, UUID> {

    List<AppointmentEntity> findByTenantIdOrderByStartAtAsc(UUID tenantId);

    List<AppointmentEntity> findByTenantIdAndUserIdOrderByStartAtAsc(UUID tenantId, UUID userId);

    List<AppointmentEntity> findByTenantIdAndStartAtBetweenOrderByStartAtAsc(
            UUID tenantId, LocalDateTime start, LocalDateTime end);

    List<AppointmentEntity> findByTenantIdAndUserIdAndStartAtBetweenOrderByStartAtAsc(
            UUID tenantId, UUID userId, LocalDateTime start, LocalDateTime end);

    List<AppointmentEntity> findByTenantIdAndStatusNotOrderByStartAtAsc(
            UUID tenantId, String status);
}
