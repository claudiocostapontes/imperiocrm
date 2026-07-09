package br.com.imperiosites.crm.core.domain.repository;

import br.com.imperiosites.crm.core.domain.entity.Appointment;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AppointmentRepository {
    Appointment save(Appointment appointment);
    Optional<Appointment> findById(UUID id);
    List<Appointment> findByTenantId(UUID tenantId);
    List<Appointment> findByTenantIdAndUserId(UUID tenantId, UUID userId);
    List<Appointment> findByTenantIdAndDateRange(UUID tenantId, LocalDateTime start, LocalDateTime end);
    List<Appointment> findByTenantIdAndUserIdAndDateRange(UUID tenantId, UUID userId, LocalDateTime start, LocalDateTime end);
    void deleteById(UUID id);
}
