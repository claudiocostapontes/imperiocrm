package br.com.imperiosites.crm.infrastructure.persistence.entity;

import br.com.imperiosites.crm.core.domain.entity.PipelineStage;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "pipeline_stages", indexes = {
    @Index(name = "idx_pipeline_stages_tenant", columnList = "tenantId"),
    @Index(name = "idx_pipeline_stages_order", columnList = "stageOrder")
})
public class PipelineStageEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(length = 500)
    private String description;

    @Column(name = "stage_order", nullable = false)
    private Integer stageOrder;

    @Column(length = 7)
    private String color;

    @Column(precision = 5, scale = 2)
    private BigDecimal probability;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    public PipelineStageEntity() {}

    public PipelineStageEntity(PipelineStage stage) {
        this.id = stage.id();
        this.tenantId = stage.tenantId();
        this.name = stage.name();
        this.description = stage.description();
        this.stageOrder = stage.stageOrder();
        this.color = stage.color();
        this.probability = stage.probability();
    }

    public PipelineStage toDomain() {
        return new PipelineStage(id, tenantId, name, description, stageOrder, color, probability, createdAt, updatedAt);
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getTenantId() { return tenantId; }
    public void setTenantId(UUID tenantId) { this.tenantId = tenantId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Integer getStageOrder() { return stageOrder; }
    public void setStageOrder(Integer stageOrder) { this.stageOrder = stageOrder; }
    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }
    public BigDecimal getProbability() { return probability; }
    public void setProbability(BigDecimal probability) { this.probability = probability; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
