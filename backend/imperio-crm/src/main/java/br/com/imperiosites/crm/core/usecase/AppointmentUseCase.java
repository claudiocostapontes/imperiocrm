package br.com.imperiosites.crm.core.usecase;

import br.com.imperiosites.crm.core.domain.entity.Appointment;
import br.com.imperiosites.crm.core.domain.repository.AppointmentRepository;
import br.com.imperiosites.crm.infrastructure.integration.google.GoogleCalendarService;
import br.com.imperiosites.crm.infrastructure.integration.outlook.OutlookCalendarService;
import br.com.imperiosites.crm.infrastructure.multitenant.TenantContext;
import br.com.imperiosites.crm.infrastructure.web.dto.request.AppointmentRequest.CreateAppointmentRequest;
import br.com.imperiosites.crm.infrastructure.web.dto.request.AppointmentRequest.UpdateAppointmentRequest;
import br.com.imperiosites.crm.shared.enums.AppointmentStatus;
import br.com.imperiosites.crm.shared.exception.DomainException;
import br.com.imperiosites.crm.shared.exception.NotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ExecutionException;

@Service
@Transactional
public class AppointmentUseCase {

    private static final Logger log = LoggerFactory.getLogger(AppointmentUseCase.class);

    private final AppointmentRepository appointmentRepository;
    private final GoogleCalendarService googleCalendarService;
    private final OutlookCalendarService outlookCalendarService;

    public AppointmentUseCase(AppointmentRepository appointmentRepository,
                              GoogleCalendarService googleCalendarService,
                              OutlookCalendarService outlookCalendarService) {
        this.appointmentRepository = appointmentRepository;
        this.googleCalendarService = googleCalendarService;
        this.outlookCalendarService = outlookCalendarService;
    }

    public Appointment createAppointment(CreateAppointmentRequest request) {
        var tenantId = getTenantId();
        var now = LocalDateTime.now();
        var appointment = new Appointment(
                UUID.randomUUID(), tenantId, null, request.companyId(), request.personId(),
                request.title(), request.description(), request.type(),
                request.startAt(), request.endAt(), request.allDay(),
                request.location(), request.color(), AppointmentStatus.SCHEDULED,
                null, null, now, now);

        appointment = appointmentRepository.save(appointment);

        if (Boolean.TRUE.equals(request.syncWithGoogle())) {
            syncWithGoogle(appointment);
        }
        if (Boolean.TRUE.equals(request.syncWithOutlook())) {
            syncWithOutlook(appointment);
        }

        return appointment;
    }

    public Appointment updateAppointment(UUID id, UpdateAppointmentRequest request) {
        var appointment = getOrThrow(id);
        var updated = new Appointment(
                appointment.id(), appointment.tenantId(), appointment.userId(),
                coalesce(request.companyId(), appointment.companyId()),
                coalesce(request.personId(), appointment.personId()),
                coalesce(request.title(), appointment.title()),
                coalesce(request.description(), appointment.description()),
                coalesce(request.type(), appointment.type()),
                coalesce(request.startAt(), appointment.startAt()),
                coalesce(request.endAt(), appointment.endAt()),
                coalesce(request.allDay(), appointment.allDay()),
                coalesce(request.location(), appointment.location()),
                coalesce(request.color(), appointment.color()),
                appointment.status(),
                appointment.googleEventId(),
                appointment.outlookEventId(),
                appointment.createdAt(),
                LocalDateTime.now());

        updated = appointmentRepository.save(updated);

        if (Boolean.TRUE.equals(request.syncWithGoogle()) && updated.googleEventId() != null) {
            syncWithGoogle(updated);
        }
        if (Boolean.TRUE.equals(request.syncWithOutlook()) && updated.outlookEventId() != null) {
            syncWithOutlook(updated);
        }

        return updated;
    }

    public Appointment cancelAppointment(UUID id) {
        var appointment = getOrThrow(id);
        if (appointment.status() == AppointmentStatus.CANCELLED) {
            throw new DomainException("Appointment is already cancelled");
        }
        var updated = updateStatus(appointment, AppointmentStatus.CANCELLED);

        if (updated.googleEventId() != null) {
            try {
                googleCalendarService.deleteEvent(updated.googleEventId()).get();
            } catch (InterruptedException | ExecutionException e) {
                log.warn("Failed to delete Google Calendar event", e);
                Thread.currentThread().interrupt();
            }
        }
        if (updated.outlookEventId() != null) {
            try {
                outlookCalendarService.deleteEvent(updated.outlookEventId()).get();
            } catch (InterruptedException | ExecutionException e) {
                log.warn("Failed to delete Outlook Calendar event", e);
                Thread.currentThread().interrupt();
            }
        }

        return updated;
    }

    public Appointment completeAppointment(UUID id) {
        var appointment = getOrThrow(id);
        if (appointment.status() == AppointmentStatus.CANCELLED) {
            throw new DomainException("Cannot complete a cancelled appointment");
        }
        return updateStatus(appointment, AppointmentStatus.COMPLETED);
    }

    @Transactional(readOnly = true)
    public List<Appointment> getAppointments(LocalDate date, UUID userId) {
        var tenantId = getTenantId();
        var start = date.atStartOfDay();
        var end = date.plusDays(1).atStartOfDay();

        if (userId != null) {
            return appointmentRepository.findByTenantIdAndUserIdAndDateRange(tenantId, userId, start, end);
        }
        return appointmentRepository.findByTenantIdAndDateRange(tenantId, start, end);
    }

    @Transactional(readOnly = true)
    public List<Appointment> getUpcomingAppointments(int days) {
        var tenantId = getTenantId();
        var now = LocalDateTime.now();
        var end = now.plusDays(days);
        return appointmentRepository.findByTenantIdAndDateRange(tenantId, now, end);
    }

    @Transactional(readOnly = true)
    public List<Appointment> getCalendarData(LocalDate start, LocalDate end, UUID userId) {
        var tenantId = getTenantId();
        var startDateTime = start.atStartOfDay();
        var endDateTime = end.atTime(LocalTime.MAX);

        if (userId != null) {
            return appointmentRepository.findByTenantIdAndUserIdAndDateRange(tenantId, userId, startDateTime, endDateTime);
        }
        return appointmentRepository.findByTenantIdAndDateRange(tenantId, startDateTime, endDateTime);
    }

    @Transactional(readOnly = true)
    public Appointment getAppointmentById(UUID id) {
        return getOrThrow(id);
    }

    public void syncWithGoogle() {
        var tenantId = getTenantId();
        var appointments = appointmentRepository.findByTenantId(tenantId);
        for (var appointment : appointments) {
            syncWithGoogle(appointment);
        }
    }

    public void syncWithOutlook() {
        var tenantId = getTenantId();
        var appointments = appointmentRepository.findByTenantId(tenantId);
        for (var appointment : appointments) {
            syncWithOutlook(appointment);
        }
    }

    private void syncWithGoogle(Appointment appointment) {
        try {
            String googleEventId;
            if (appointment.googleEventId() != null) {
                googleEventId = googleCalendarService.updateEvent(appointment.googleEventId(), appointment).get();
            } else {
                googleEventId = googleCalendarService.createEvent(appointment).get();
            }
            var synced = new Appointment(
                    appointment.id(), appointment.tenantId(), appointment.userId(),
                    appointment.companyId(), appointment.personId(), appointment.title(),
                    appointment.description(), appointment.type(), appointment.startAt(),
                    appointment.endAt(), appointment.allDay(), appointment.location(),
                    appointment.color(), appointment.status(), googleEventId,
                    appointment.outlookEventId(), appointment.createdAt(), LocalDateTime.now());
            appointmentRepository.save(synced);
        } catch (InterruptedException | ExecutionException e) {
            log.warn("Failed to sync appointment {} with Google Calendar", appointment.id(), e);
            Thread.currentThread().interrupt();
        }
    }

    private void syncWithOutlook(Appointment appointment) {
        try {
            String outlookEventId;
            if (appointment.outlookEventId() != null) {
                outlookEventId = outlookCalendarService.updateEvent(appointment.outlookEventId(), appointment).get();
            } else {
                outlookEventId = outlookCalendarService.createEvent(appointment).get();
            }
            var synced = new Appointment(
                    appointment.id(), appointment.tenantId(), appointment.userId(),
                    appointment.companyId(), appointment.personId(), appointment.title(),
                    appointment.description(), appointment.type(), appointment.startAt(),
                    appointment.endAt(), appointment.allDay(), appointment.location(),
                    appointment.color(), appointment.status(), appointment.googleEventId(),
                    outlookEventId, appointment.createdAt(), LocalDateTime.now());
            appointmentRepository.save(synced);
        } catch (InterruptedException | ExecutionException e) {
            log.warn("Failed to sync appointment {} with Outlook Calendar", appointment.id(), e);
            Thread.currentThread().interrupt();
        }
    }

    private Appointment updateStatus(Appointment appointment, AppointmentStatus status) {
        var updated = new Appointment(
                appointment.id(), appointment.tenantId(), appointment.userId(),
                appointment.companyId(), appointment.personId(), appointment.title(),
                appointment.description(), appointment.type(), appointment.startAt(),
                appointment.endAt(), appointment.allDay(), appointment.location(),
                appointment.color(), status, appointment.googleEventId(),
                appointment.outlookEventId(), appointment.createdAt(), LocalDateTime.now());
        return appointmentRepository.save(updated);
    }

    private Appointment getOrThrow(UUID id) {
        return appointmentRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Appointment", id));
    }

    private UUID getTenantId() {
        var tid = TenantContext.getTenantId();
        if (tid == null) throw new NotFoundException("Tenant context not found");
        return UUID.fromString(String.valueOf(tid));
    }

    private <T> T coalesce(T a, T b) {
        return a != null ? a : b;
    }
}
