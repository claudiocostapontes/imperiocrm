package br.com.imperiosites.crm.infrastructure.web.dto.request;

import br.com.imperiosites.crm.shared.enums.AppointmentType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.UUID;

public final class AppointmentRequest {

    private AppointmentRequest() {}

    public record CreateAppointmentRequest(
            @NotBlank String title,
            String description,
            @NotNull AppointmentType type,
            @NotNull LocalDateTime startAt,
            @NotNull LocalDateTime endAt,
            Boolean allDay,
            String location,
            String color,
            UUID companyId,
            UUID personId,
            Boolean syncWithGoogle,
            Boolean syncWithOutlook
    ) {}

    public record UpdateAppointmentRequest(
            String title,
            String description,
            AppointmentType type,
            LocalDateTime startAt,
            LocalDateTime endAt,
            Boolean allDay,
            String location,
            String color,
            UUID companyId,
            UUID personId,
            Boolean syncWithGoogle,
            Boolean syncWithOutlook
    ) {}
}
