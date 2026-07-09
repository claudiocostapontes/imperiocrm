package br.com.imperiosites.crm.core.domain.entity;

import br.com.imperiosites.crm.shared.enums.AppointmentStatus;
import br.com.imperiosites.crm.shared.enums.AppointmentType;

import java.time.LocalDateTime;
import java.util.UUID;

public record Appointment(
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
    public Appointment {
        if (title == null || title.isBlank()) throw new IllegalArgumentException("title cannot be blank");
        if (tenantId == null) throw new IllegalArgumentException("tenantId cannot be null");
        if (type == null) type = AppointmentType.MEETING;
        if (status == null) status = AppointmentStatus.SCHEDULED;
        if (allDay == null) allDay = false;
        if (color == null) color = "#6366F1";
    }
}
