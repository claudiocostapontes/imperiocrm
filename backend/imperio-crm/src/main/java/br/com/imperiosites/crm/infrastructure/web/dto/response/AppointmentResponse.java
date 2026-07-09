package br.com.imperiosites.crm.infrastructure.web.dto.response;

import br.com.imperiosites.crm.core.domain.entity.Appointment;
import br.com.imperiosites.crm.shared.enums.AppointmentStatus;
import br.com.imperiosites.crm.shared.enums.AppointmentType;

import java.time.LocalDateTime;
import java.util.UUID;

public record AppointmentResponse(
        UUID id,
        UUID tenantId,
        UUID userId,
        UUID companyId,
        UUID personId,
        String title,
        String description,
        AppointmentType type,
        LocalDateTime startAt,
        LocalDateTime endAt,
        Boolean allDay,
        String location,
        String color,
        AppointmentStatus status,
        String googleEventId,
        String outlookEventId,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static AppointmentResponse from(Appointment a) {
        return new AppointmentResponse(
                a.id(), a.tenantId(), a.userId(), a.companyId(), a.personId(),
                a.title(), a.description(), a.type(), a.startAt(), a.endAt(),
                a.allDay(), a.location(), a.color(), a.status(),
                a.googleEventId(), a.outlookEventId(), a.createdAt(), a.updatedAt());
    }
}
