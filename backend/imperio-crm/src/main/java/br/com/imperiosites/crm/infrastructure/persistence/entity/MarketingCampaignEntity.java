package br.com.imperiosites.crm.infrastructure.persistence.entity;

import br.com.imperiosites.crm.core.domain.entity.MarketingCampaign;
import br.com.imperiosites.crm.shared.enums.CampaignStatus;
import br.com.imperiosites.crm.shared.enums.CampaignType;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "marketing_campaigns", indexes = {
    @Index(name = "idx_marketing_campaigns_tenant", columnList = "tenantId")
})
public class MarketingCampaignEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;

    @Column(nullable = false, length = 300)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CampaignType type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CampaignStatus status;

    @Column(length = 500)
    private String subject;

    @Column(name = "sender_email", length = 255)
    private String senderEmail;

    @Column(name = "sender_name", length = 200)
    private String senderName;

    @Column(name = "template_id")
    private UUID templateId;

    @Column(name = "scheduled_at")
    private LocalDateTime scheduledAt;

    @Column(name = "sent_at")
    private LocalDateTime sentAt;

    @Column(name = "total_recipients")
    private Integer totalRecipients;

    @Column(name = "success_count")
    private Integer successCount;

    @Column(name = "open_count")
    private Integer openCount;

    @Column(name = "click_count")
    private Integer clickCount;

    @Column(name = "bounce_count")
    private Integer bounceCount;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public MarketingCampaignEntity() {}

    public MarketingCampaignEntity(MarketingCampaign campaign) {
        this.id = campaign.id();
        this.tenantId = campaign.tenantId();
        this.name = campaign.name();
        this.description = campaign.description();
        this.type = campaign.type();
        this.status = campaign.status();
        this.subject = campaign.subject();
        this.senderEmail = campaign.senderEmail();
        this.senderName = campaign.senderName();
        this.templateId = campaign.templateId();
        this.scheduledAt = campaign.scheduledAt();
        this.sentAt = campaign.sentAt();
        this.totalRecipients = campaign.totalRecipients();
        this.successCount = campaign.successCount();
        this.openCount = campaign.openCount();
        this.clickCount = campaign.clickCount();
        this.bounceCount = campaign.bounceCount();
    }

    public MarketingCampaign toDomain() {
        return new MarketingCampaign(id, tenantId, name, description, type, status, subject,
                senderEmail, senderName, templateId, scheduledAt, sentAt, totalRecipients,
                successCount, openCount, clickCount, bounceCount, createdAt, updatedAt);
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getTenantId() { return tenantId; }
    public void setTenantId(UUID tenantId) { this.tenantId = tenantId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public CampaignType getType() { return type; }
    public void setType(CampaignType type) { this.type = type; }
    public CampaignStatus getStatus() { return status; }
    public void setStatus(CampaignStatus status) { this.status = status; }
    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }
    public String getSenderEmail() { return senderEmail; }
    public void setSenderEmail(String senderEmail) { this.senderEmail = senderEmail; }
    public String getSenderName() { return senderName; }
    public void setSenderName(String senderName) { this.senderName = senderName; }
    public UUID getTemplateId() { return templateId; }
    public void setTemplateId(UUID templateId) { this.templateId = templateId; }
    public LocalDateTime getScheduledAt() { return scheduledAt; }
    public void setScheduledAt(LocalDateTime scheduledAt) { this.scheduledAt = scheduledAt; }
    public LocalDateTime getSentAt() { return sentAt; }
    public void setSentAt(LocalDateTime sentAt) { this.sentAt = sentAt; }
    public Integer getTotalRecipients() { return totalRecipients; }
    public void setTotalRecipients(Integer totalRecipients) { this.totalRecipients = totalRecipients; }
    public Integer getSuccessCount() { return successCount; }
    public void setSuccessCount(Integer successCount) { this.successCount = successCount; }
    public Integer getOpenCount() { return openCount; }
    public void setOpenCount(Integer openCount) { this.openCount = openCount; }
    public Integer getClickCount() { return clickCount; }
    public void setClickCount(Integer clickCount) { this.clickCount = clickCount; }
    public Integer getBounceCount() { return bounceCount; }
    public void setBounceCount(Integer bounceCount) { this.bounceCount = bounceCount; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
