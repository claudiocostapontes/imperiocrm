package br.com.imperiosites.crm.core.domain.entity;

import java.time.LocalDateTime;
import java.util.UUID;

public record AppointmentReminder(
        UUID id,
        UUID appointmentId,
        LocalDateTime remindAt,
        Boolean sent,
        ReminderType type
) {
    public enum ReminderType {
        REMINDER_EMAIL,
        REMINDER_PUSH
    }

    public AppointmentReminder {
        if (appointmentId == null) throw new IllegalArgumentException("appointmentId cannot be null");
        if (remindAt == null) throw new IllegalArgumentException("remindAt cannot be null");
        if (sent == null) sent = false;
        if (type == null) type = ReminderType.REMINDER_EMAIL;
    }
}
