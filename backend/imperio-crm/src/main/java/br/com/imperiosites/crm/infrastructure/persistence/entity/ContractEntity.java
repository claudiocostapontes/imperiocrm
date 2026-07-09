package br.com.imperiosites.crm.infrastructure.persistence.entity;

import br.com.imperiosites.crm.core.domain.entity.Contract;
import br.com.imperiosites.crm.shared.enums.ContractStatus;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "contracts", indexes = {
    @Index(name = "idx_contracts_tenant", columnList = "tenantId"),
    @Index(name = "idx_contracts_status", columnList = "status"),
    @Index(name = "idx_contracts_proposal", columnList = "proposalId")
})
public class ContractEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;

    @Column(name = "proposal_id")
    private UUID proposalId;

    @Column(name = "company_id")
    private UUID companyId;

    @Column(nullable = false, length = 300)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String content;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ContractStatus status;

    @Column(nullable = false)
    private Integer version;

    @Column(name = "signed_at")
    private LocalDateTime signedAt;

    @Column(name = "signed_by", length = 200)
    private String signedBy;

    @Column(name = "signature_data", columnDefinition = "TEXT")
    private String signatureData;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    public ContractEntity() {}

    public ContractEntity(Contract contract) {
        this.id = contract.id();
        this.tenantId = contract.tenantId();
        this.proposalId = contract.proposalId();
        this.companyId = contract.companyId();
        this.title = contract.title();
        this.content = contract.content();
        this.status = contract.status();
        this.version = contract.version();
        this.signedAt = contract.signedAt();
        this.signedBy = contract.signedBy();
        this.signatureData = contract.signatureData();
    }

    public Contract toDomain() {
        return new Contract(id, tenantId, proposalId, companyId, title, content,
                status, version, signedAt, signedBy, signatureData, createdAt, updatedAt);
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getTenantId() { return tenantId; }
    public void setTenantId(UUID tenantId) { this.tenantId = tenantId; }
    public UUID getProposalId() { return proposalId; }
    public void setProposalId(UUID proposalId) { this.proposalId = proposalId; }
    public UUID getCompanyId() { return companyId; }
    public void setCompanyId(UUID companyId) { this.companyId = companyId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public ContractStatus getStatus() { return status; }
    public void setStatus(ContractStatus status) { this.status = status; }
    public Integer getVersion() { return version; }
    public void setVersion(Integer version) { this.version = version; }
    public LocalDateTime getSignedAt() { return signedAt; }
    public void setSignedAt(LocalDateTime signedAt) { this.signedAt = signedAt; }
    public String getSignedBy() { return signedBy; }
    public void setSignedBy(String signedBy) { this.signedBy = signedBy; }
    public String getSignatureData() { return signatureData; }
    public void setSignatureData(String signatureData) { this.signatureData = signatureData; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
