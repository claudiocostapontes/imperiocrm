package br.com.imperiosites.crm.infrastructure.persistence.repository;

import br.com.imperiosites.crm.core.domain.entity.Appointment;
import br.com.imperiosites.crm.core.domain.repository.AppointmentRepository;
import br.com.imperiosites.crm.infrastructure.persistence.entity.AppointmentEntity;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class AppointmentRepositoryAdapter implements AppointmentRepository {

    private final AppointmentJpaRepository jpaRepository;

    public AppointmentRepositoryAdapter(AppointmentJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Appointment save(Appointment appointment) {
        return jpaRepository.save(new AppointmentEntity(appointment)).toDomain();
    }

    @Override
    public Optional<Appointment> findById(UUID id) {
        return jpaRepository.findById(id).map(AppointmentEntity::toDomain);
    }

    @Override
    public List<Appointment> findByTenantId(UUID tenantId) {
        return jpaRepository.findByTenantIdOrderByStartAtAsc(tenantId).stream()
                .map(AppointmentEntity::toDomain)
                .toList();
    }

    @Override
    public List<Appointment> findByTenantIdAndUserId(UUID tenantId, UUID userId) {
        return jpaRepository.findByTenantIdAndUserIdOrderByStartAtAsc(tenantId, userId).stream()
                .map(AppointmentEntity::toDomain)
                .toList();
    }

    @Override
    public List<Appointment> findByTenantIdAndDateRange(UUID tenantId, LocalDateTime start, LocalDateTime end) {
        return jpaRepository.findByTenantIdAndStartAtBetweenOrderByStartAtAsc(tenantId, start, end).stream()
                .map(AppointmentEntity::toDomain)
                .toList();
    }

    @Override
    public List<Appointment> findByTenantIdAndUserIdAndDateRange(UUID tenantId, UUID userId, LocalDateTime start, LocalDateTime end) {
        return jpaRepository.findByTenantIdAndUserIdAndStartAtBetweenOrderByStartAtAsc(tenantId, userId, start, end).stream()
                .map(AppointmentEntity::toDomain)
                .toList();
    }

    @Override
    public void deleteById(UUID id) {
        jpaRepository.deleteById(id);
    }
}
