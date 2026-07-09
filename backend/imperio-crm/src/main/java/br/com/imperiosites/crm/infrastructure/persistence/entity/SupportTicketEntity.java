package br.com.imperiosites.crm.infrastructure.persistence.entity;

import br.com.imperiosites.crm.core.domain.entity.SupportTicket;
import br.com.imperiosites.crm.shared.enums.TicketPriority;
import br.com.imperiosites.crm.shared.enums.TicketStatus;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "support_tickets", indexes = {
    @Index(name = "idx_support_tickets_tenant", columnList = "tenantId"),
    @Index(name = "idx_support_tickets_status", columnList = "status"),
    @Index(name = "idx_support_tickets_priority", columnList = "priority"),
    @Index(name = "idx_support_tickets_assigned", columnList = "assignedTo")
})
public class SupportTicketEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;

    @Column(name = "company_id")
    private UUID companyId;

    @Column(name = "client_site_id")
    private UUID clientSiteId;

    @Column(name = "assigned_to")
    private UUID assignedTo;

    @Column(nullable = false, length = 300)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TicketPriority priority;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TicketStatus status;

    @Column(length = 100)
    private String category;

    @Column(name = "sla_deadline")
    private LocalDateTime slaDeadline;

    @Column(name = "resolved_at")
    private LocalDateTime resolvedAt;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public SupportTicketEntity() {}

    public SupportTicketEntity(SupportTicket ticket) {
        this.id = ticket.id();
        this.tenantId = ticket.tenantId();
        this.companyId = ticket.companyId();
        this.clientSiteId = ticket.clientSiteId();
        this.assignedTo = ticket.assignedTo();
        this.title = ticket.title();
        this.description = ticket.description();
        this.priority = ticket.priority();
        this.status = ticket.status();
        this.category = ticket.category();
        this.slaDeadline = ticket.slaDeadline();
        this.resolvedAt = ticket.resolvedAt();
    }

    public SupportTicket toDomain() {
        return new SupportTicket(id, tenantId, companyId, clientSiteId, assignedTo, title, description,
                priority, status, category, slaDeadline, resolvedAt, createdAt, updatedAt);
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getTenantId() { return tenantId; }
    public void setTenantId(UUID tenantId) { this.tenantId = tenantId; }
    public UUID getCompanyId() { return companyId; }
    public void setCompanyId(UUID companyId) { this.companyId = companyId; }
    public UUID getClientSiteId() { return clientSiteId; }
    public void setClientSiteId(UUID clientSiteId) { this.clientSiteId = clientSiteId; }
    public UUID getAssignedTo() { return assignedTo; }
    public void setAssignedTo(UUID assignedTo) { this.assignedTo = assignedTo; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public TicketPriority getPriority() { return priority; }
    public void setPriority(TicketPriority priority) { this.priority = priority; }
    public TicketStatus getStatus() { return status; }
    public void setStatus(TicketStatus status) { this.status = status; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public LocalDateTime getSlaDeadline() { return slaDeadline; }
    public void setSlaDeadline(LocalDateTime slaDeadline) { this.slaDeadline = slaDeadline; }
    public LocalDateTime getResolvedAt() { return resolvedAt; }
    public void setResolvedAt(LocalDateTime resolvedAt) { this.resolvedAt = resolvedAt; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
