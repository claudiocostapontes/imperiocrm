package br.com.imperiosites.crm.infrastructure.persistence.entity;

import br.com.imperiosites.crm.core.domain.entity.Deal;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "deals", indexes = {
    @Index(name = "idx_deals_tenant", columnList = "tenantId"),
    @Index(name = "idx_deals_stage", columnList = "pipelineStageId"),
    @Index(name = "idx_deals_company", columnList = "companyId"),
    @Index(name = "idx_deals_person", columnList = "personId")
})
public class DealEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;

    @Column(name = "company_id")
    private UUID companyId;

    @Column(name = "person_id")
    private UUID personId;

    @Column(name = "pipeline_stage_id", nullable = false)
    private UUID pipelineStageId;

    @Column(nullable = false, length = 300)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(precision = 15, scale = 2)
    private BigDecimal value;

    @Column(length = 3)
    private String currency;

    private Integer probability;

    @Column(name = "expected_close_date")
    private LocalDate expectedCloseDate;

    @Column(name = "closed_at")
    private LocalDateTime closedAt;

    @Column(name = "lost_reason", length = 500)
    private String lostReason;

    @Column(length = 50)
    private String source;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    public DealEntity() {}

    public DealEntity(Deal deal) {
        this.id = deal.id();
        this.tenantId = deal.tenantId();
        this.companyId = deal.companyId();
        this.personId = deal.personId();
        this.pipelineStageId = deal.pipelineStageId();
        this.title = deal.title();
        this.description = deal.description();
        this.value = deal.value();
        this.currency = deal.currency();
        this.probability = deal.probability();
        this.expectedCloseDate = deal.expectedCloseDate();
        this.closedAt = deal.closedAt();
        this.lostReason = deal.lostReason();
        this.source = deal.source();
    }

    public Deal toDomain() {
        return new Deal(id, tenantId, companyId, personId, pipelineStageId, title, description,
                value, currency, probability, expectedCloseDate, closedAt, lostReason, source,
                createdAt, updatedAt);
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getTenantId() { return tenantId; }
    public void setTenantId(UUID tenantId) { this.tenantId = tenantId; }
    public UUID getCompanyId() { return companyId; }
    public void setCompanyId(UUID companyId) { this.companyId = companyId; }
    public UUID getPersonId() { return personId; }
    public void setPersonId(UUID personId) { this.personId = personId; }
    public UUID getPipelineStageId() { return pipelineStageId; }
    public void setPipelineStageId(UUID pipelineStageId) { this.pipelineStageId = pipelineStageId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public BigDecimal getValue() { return value; }
    public void setValue(BigDecimal value) { this.value = value; }
    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }
    public Integer getProbability() { return probability; }
    public void setProbability(Integer probability) { this.probability = probability; }
    public LocalDate getExpectedCloseDate() { return expectedCloseDate; }
    public void setExpectedCloseDate(LocalDate expectedCloseDate) { this.expectedCloseDate = expectedCloseDate; }
    public LocalDateTime getClosedAt() { return closedAt; }
    public void setClosedAt(LocalDateTime closedAt) { this.closedAt = closedAt; }
    public String getLostReason() { return lostReason; }
    public void setLostReason(String lostReason) { this.lostReason = lostReason; }
    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
