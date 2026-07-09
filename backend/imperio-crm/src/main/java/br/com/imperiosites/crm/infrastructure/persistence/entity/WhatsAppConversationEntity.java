package br.com.imperiosites.crm.infrastructure.persistence.entity;

import br.com.imperiosites.crm.core.domain.entity.WhatsAppConversation;
import br.com.imperiosites.crm.shared.enums.WhatsAppConversationStatus;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "whatsapp_conversations", indexes = {
    @Index(name = "idx_wp_conversations_tenant", columnList = "tenantId"),
    @Index(name = "idx_wp_conversations_number", columnList = "contactNumber")
})
public class WhatsAppConversationEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;

    @Column(name = "person_id")
    private UUID personId;

    @Column(name = "company_id")
    private UUID companyId;

    @Column(name = "contact_number", nullable = false, length = 20)
    private String contactNumber;

    @Column(name = "contact_name", length = 200)
    private String contactName;

    @Column(name = "last_message", columnDefinition = "TEXT")
    private String lastMessage;

    @Column(name = "unread_count")
    private int unreadCount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private WhatsAppConversationStatus status;

    @Column(name = "assigned_to")
    private UUID assignedTo;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public WhatsAppConversationEntity() {}

    public WhatsAppConversationEntity(WhatsAppConversation conversation) {
        this.id = conversation.id();
        this.tenantId = conversation.tenantId();
        this.personId = conversation.personId();
        this.companyId = conversation.companyId();
        this.contactNumber = conversation.contactNumber();
        this.contactName = conversation.contactName();
        this.lastMessage = conversation.lastMessage();
        this.unreadCount = conversation.unreadCount();
        this.status = conversation.status();
        this.assignedTo = conversation.assignedTo();
    }

    public WhatsAppConversation toDomain() {
        return new WhatsAppConversation(id, tenantId, personId, companyId,
                contactNumber, contactName, lastMessage, unreadCount, status,
                assignedTo, createdAt, updatedAt);
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getTenantId() { return tenantId; }
    public void setTenantId(UUID tenantId) { this.tenantId = tenantId; }
    public UUID getPersonId() { return personId; }
    public void setPersonId(UUID personId) { this.personId = personId; }
    public UUID getCompanyId() { return companyId; }
    public void setCompanyId(UUID companyId) { this.companyId = companyId; }
    public String getContactNumber() { return contactNumber; }
    public void setContactNumber(String contactNumber) { this.contactNumber = contactNumber; }
    public String getContactName() { return contactName; }
    public void setContactName(String contactName) { this.contactName = contactName; }
    public String getLastMessage() { return lastMessage; }
    public void setLastMessage(String lastMessage) { this.lastMessage = lastMessage; }
    public int getUnreadCount() { return unreadCount; }
    public void setUnreadCount(int unreadCount) { this.unreadCount = unreadCount; }
    public WhatsAppConversationStatus getStatus() { return status; }
    public void setStatus(WhatsAppConversationStatus status) { this.status = status; }
    public UUID getAssignedTo() { return assignedTo; }
    public void setAssignedTo(UUID assignedTo) { this.assignedTo = assignedTo; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
