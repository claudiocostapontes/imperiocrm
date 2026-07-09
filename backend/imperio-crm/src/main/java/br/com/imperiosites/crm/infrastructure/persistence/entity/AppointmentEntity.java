package br.com.imperiosites.crm.infrastructure.persistence.entity;

import br.com.imperiosites.crm.core.domain.entity.Appointment;
import br.com.imperiosites.crm.shared.enums.AppointmentStatus;
import br.com.imperiosites.crm.shared.enums.AppointmentType;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "appointments", indexes = {
    @Index(name = "idx_appointments_tenant", columnList = "tenantId"),
    @Index(name = "idx_appointments_user", columnList = "userId"),
    @Index(name = "idx_appointments_start", columnList = "startAt"),
    @Index(name = "idx_appointments_status", columnList = "status")
})
public class AppointmentEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;

    @Column(name = "user_id")
    private UUID userId;

    @Column(name = "company_id")
    private UUID companyId;

    @Column(name = "person_id")
    private UUID personId;

    @Column(nullable = false, length = 300)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AppointmentType type;

    @Column(name = "start_at", nullable = false)
    private LocalDateTime startAt;

    @Column(name = "end_at", nullable = false)
    private LocalDateTime endAt;

    @Column(name = "all_day")
    private Boolean allDay;

    @Column(length = 500)
    private String location;

    @Column(length = 7)
    private String color;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AppointmentStatus status;

    @Column(name = "google_event_id", length = 500)
    private String googleEventId;

    @Column(name = "outlook_event_id", length = 500)
    private String outlookEventId;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public AppointmentEntity() {}

    public AppointmentEntity(Appointment appointment) {
        this.id = appointment.id();
        this.tenantId = appointment.tenantId();
        this.userId = appointment.userId();
        this.companyId = appointment.companyId();
        this.personId = appointment.personId();
        this.title = appointment.title();
        this.description = appointment.description();
        this.type = appointment.type();
        this.startAt = appointment.startAt();
        this.endAt = appointment.endAt();
        this.allDay = appointment.allDay();
        this.location = appointment.location();
        this.color = appointment.color();
        this.status = appointment.status();
        this.googleEventId = appointment.googleEventId();
        this.outlookEventId = appointment.outlookEventId();
    }

    public Appointment toDomain() {
        return new Appointment(id, tenantId, userId, companyId, personId, title, description,
                type, startAt, endAt, allDay, location, color, status,
                googleEventId, outlookEventId, createdAt, updatedAt);
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getTenantId() { return tenantId; }
    public void setTenantId(UUID tenantId) { this.tenantId = tenantId; }
    public UUID getUserId() { return userId; }
    public void setUserId(UUID userId) { this.userId = userId; }
    public UUID getCompanyId() { return companyId; }
    public void setCompanyId(UUID companyId) { this.companyId = companyId; }
    public UUID getPersonId() { return personId; }
    public void setPersonId(UUID personId) { this.personId = personId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public AppointmentType getType() { return type; }
    public void setType(AppointmentType type) { this.type = type; }
    public LocalDateTime getStartAt() { return startAt; }
    public void setStartAt(LocalDateTime startAt) { this.startAt = startAt; }
    public LocalDateTime getEndAt() { return endAt; }
    public void setEndAt(LocalDateTime endAt) { this.endAt = endAt; }
    public Boolean getAllDay() { return allDay; }
    public void setAllDay(Boolean allDay) { this.allDay = allDay; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }
    public AppointmentStatus getStatus() { return status; }
    public void setStatus(AppointmentStatus status) { this.status = status; }
    public String getGoogleEventId() { return googleEventId; }
    public void setGoogleEventId(String googleEventId) { this.googleEventId = googleEventId; }
    public String getOutlookEventId() { return outlookEventId; }
    public void setOutlookEventId(String outlookEventId) { this.outlookEventId = outlookEventId; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
