package br.com.imperiosites.crm.infrastructure.persistence.entity;

import br.com.imperiosites.crm.core.domain.entity.CampaignRecipient;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "campaign_recipients", indexes = {
    @Index(name = "idx_campaign_recipients_campaign", columnList = "campaignId")
})
public class CampaignRecipientEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "campaign_id", nullable = false)
    private UUID campaignId;

    @Column(name = "person_id")
    private UUID personId;

    @Column(length = 255)
    private String email;

    @Column(nullable = false)
    private Boolean sent;

    @Column(name = "opened_at")
    private LocalDateTime openedAt;

    @Column(name = "clicked_at")
    private LocalDateTime clickedAt;

    @Column(nullable = false)
    private Boolean bounced;

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public CampaignRecipientEntity() {}

    public CampaignRecipientEntity(CampaignRecipient recipient) {
        this.id = recipient.id();
        this.campaignId = recipient.campaignId();
        this.personId = recipient.personId();
        this.email = recipient.email();
        this.sent = recipient.sent();
        this.openedAt = recipient.openedAt();
        this.clickedAt = recipient.clickedAt();
        this.bounced = recipient.bounced();
        this.errorMessage = recipient.errorMessage();
    }

    public CampaignRecipient toDomain() {
        return new CampaignRecipient(id, campaignId, personId, email, sent,
                openedAt, clickedAt, bounced, errorMessage, createdAt);
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getCampaignId() { return campaignId; }
    public void setCampaignId(UUID campaignId) { this.campaignId = campaignId; }
    public UUID getPersonId() { return personId; }
    public void setPersonId(UUID personId) { this.personId = personId; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public Boolean getSent() { return sent; }
    public void setSent(Boolean sent) { this.sent = sent; }
    public LocalDateTime getOpenedAt() { return openedAt; }
    public void setOpenedAt(LocalDateTime openedAt) { this.openedAt = openedAt; }
    public LocalDateTime getClickedAt() { return clickedAt; }
    public void setClickedAt(LocalDateTime clickedAt) { this.clickedAt = clickedAt; }
    public Boolean getBounced() { return bounced; }
    public void setBounced(Boolean bounced) { this.bounced = bounced; }
    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
