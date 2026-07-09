package br.com.imperiosites.crm.infrastructure.persistence.entity;

import br.com.imperiosites.crm.core.domain.entity.AppointmentReminder;
import br.com.imperiosites.crm.core.domain.entity.AppointmentReminder.ReminderType;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "appointment_reminders", indexes = {
    @Index(name = "idx_appointment_reminders_appointment", columnList = "appointmentId")
})
public class AppointmentReminderEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "appointment_id", nullable = false)
    private UUID appointmentId;

    @Column(name = "remind_at", nullable = false)
    private LocalDateTime remindAt;

    @Column(nullable = false)
    private Boolean sent;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ReminderType type;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public AppointmentReminderEntity() {}

    public AppointmentReminderEntity(AppointmentReminder reminder) {
        this.id = reminder.id();
        this.appointmentId = reminder.appointmentId();
        this.remindAt = reminder.remindAt();
        this.sent = reminder.sent();
        this.type = reminder.type();
    }

    public AppointmentReminder toDomain() {
        return new AppointmentReminder(id, appointmentId, remindAt, sent, type);
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getAppointmentId() { return appointmentId; }
    public void setAppointmentId(UUID appointmentId) { this.appointmentId = appointmentId; }
    public LocalDateTime getRemindAt() { return remindAt; }
    public void setRemindAt(LocalDateTime remindAt) { this.remindAt = remindAt; }
    public Boolean getSent() { return sent; }
    public void setSent(Boolean sent) { this.sent = sent; }
    public ReminderType getType() { return type; }
    public void setType(ReminderType type) { this.type = type; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
