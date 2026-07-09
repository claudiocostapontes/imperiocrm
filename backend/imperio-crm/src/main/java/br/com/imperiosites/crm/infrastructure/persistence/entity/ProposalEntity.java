package br.com.imperiosites.crm.infrastructure.persistence.entity;

import br.com.imperiosites.crm.core.domain.entity.Proposal;
import br.com.imperiosites.crm.core.domain.entity.ProposalItem;
import br.com.imperiosites.crm.shared.enums.ProposalStatus;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "proposals", indexes = {
    @Index(name = "idx_proposals_tenant", columnList = "tenantId"),
    @Index(name = "idx_proposals_deal", columnList = "dealId")
})
public class ProposalEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;

    @Column(name = "deal_id")
    private UUID dealId;

    @Column(name = "company_id")
    private UUID companyId;

    @Column(name = "person_id")
    private UUID personId;

    @Column(nullable = false, length = 300)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "total_value", nullable = false, precision = 15, scale = 2)
    private BigDecimal totalValue;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ProposalStatus status;

    @Column(name = "valid_until")
    private LocalDate validUntil;

    @Column(name = "pdf_url", length = 500)
    private String pdfUrl;

    @Column(name = "created_by")
    private UUID createdBy;

    @OneToMany(mappedBy = "proposalId", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<ProposalItemEntity> items = new ArrayList<>();

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    public ProposalEntity() {}

    public ProposalEntity(Proposal proposal) {
        this.id = proposal.id();
        this.tenantId = proposal.tenantId();
        this.dealId = proposal.dealId();
        this.companyId = proposal.companyId();
        this.personId = proposal.personId();
        this.title = proposal.title();
        this.description = proposal.description();
        this.totalValue = proposal.totalValue();
        this.status = proposal.status();
        this.validUntil = proposal.validUntil();
        this.pdfUrl = proposal.pdfUrl();
        this.createdBy = proposal.createdBy();
        if (proposal.items() != null) {
            this.items = proposal.items().stream()
                    .map(ProposalItemEntity::new)
                    .toList();
        }
    }

    public Proposal toDomain() {
        var domainItems = items != null
                ? items.stream().map(ProposalItemEntity::toDomain).toList()
                : Collections.<ProposalItem>emptyList();
        return new Proposal(id, tenantId, dealId, companyId, personId, title, description,
                totalValue, status, validUntil, pdfUrl, createdBy, domainItems, createdAt, updatedAt);
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getTenantId() { return tenantId; }
    public void setTenantId(UUID tenantId) { this.tenantId = tenantId; }
    public UUID getDealId() { return dealId; }
    public void setDealId(UUID dealId) { this.dealId = dealId; }
    public UUID getCompanyId() { return companyId; }
    public void setCompanyId(UUID companyId) { this.companyId = companyId; }
    public UUID getPersonId() { return personId; }
    public void setPersonId(UUID personId) { this.personId = personId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public BigDecimal getTotalValue() { return totalValue; }
    public void setTotalValue(BigDecimal totalValue) { this.totalValue = totalValue; }
    public ProposalStatus getStatus() { return status; }
    public void setStatus(ProposalStatus status) { this.status = status; }
    public LocalDate getValidUntil() { return validUntil; }
    public void setValidUntil(LocalDate validUntil) { this.validUntil = validUntil; }
    public String getPdfUrl() { return pdfUrl; }
    public void setPdfUrl(String pdfUrl) { this.pdfUrl = pdfUrl; }
    public UUID getCreatedBy() { return createdBy; }
    public void setCreatedBy(UUID createdBy) { this.createdBy = createdBy; }
    public List<ProposalItemEntity> getItems() { return items; }
    public void setItems(List<ProposalItemEntity> items) { this.items = items; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
