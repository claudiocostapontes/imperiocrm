package br.com.imperiosites.crm.infrastructure.persistence.entity;

import br.com.imperiosites.crm.core.domain.entity.Tenant;
import br.com.imperiosites.crm.core.domain.valueobject.Document;
import br.com.imperiosites.crm.shared.enums.DocumentType;
import br.com.imperiosites.crm.shared.enums.TenantStatus;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "tenants")
public class TenantEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(nullable = false, unique = true, length = 100)
    private String slug;

    @Column(length = 20)
    private String documentNumber;

    @Enumerated(EnumType.STRING)
    @Column(length = 10)
    private DocumentType documentType;

    @Column(nullable = false, length = 255)
    private String email;

    @Column(length = 20)
    private String phone;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TenantStatus status;

    @Column(length = 50)
    private String subscriptionPlan;

    private LocalDateTime trialEndsAt;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    public TenantEntity() {}

    public TenantEntity(Tenant tenant) {
        this.id = tenant.id();
        this.name = tenant.name();
        this.slug = tenant.slug();
        if (tenant.document() != null) {
            this.documentNumber = tenant.document().unformatted();
            this.documentType = tenant.document().type();
        }
        this.email = tenant.email();
        this.phone = tenant.phone();
        this.status = tenant.status();
        this.subscriptionPlan = tenant.subscriptionPlan();
        this.trialEndsAt = tenant.trialEndsAt();
    }

    public Tenant toDomain() {
        Document doc = null;
        if (documentNumber != null && documentType != null) {
            doc = new Document(documentNumber, documentType);
        }
        return new Tenant(id, name, slug, doc, email, phone, status,
                subscriptionPlan, trialEndsAt, createdAt, updatedAt);
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getSlug() { return slug; }
    public void setSlug(String slug) { this.slug = slug; }
    public String getDocumentNumber() { return documentNumber; }
    public void setDocumentNumber(String documentNumber) { this.documentNumber = documentNumber; }
    public DocumentType getDocumentType() { return documentType; }
    public void setDocumentType(DocumentType documentType) { this.documentType = documentType; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public TenantStatus getStatus() { return status; }
    public void setStatus(TenantStatus status) { this.status = status; }
    public String getSubscriptionPlan() { return subscriptionPlan; }
    public void setSubscriptionPlan(String subscriptionPlan) { this.subscriptionPlan = subscriptionPlan; }
    public LocalDateTime getTrialEndsAt() { return trialEndsAt; }
    public void setTrialEndsAt(LocalDateTime trialEndsAt) { this.trialEndsAt = trialEndsAt; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
