package br.com.imperiosites.crm.infrastructure.persistence.entity;

import br.com.imperiosites.crm.core.domain.entity.Company;
import br.com.imperiosites.crm.core.domain.valueobject.Address;
import br.com.imperiosites.crm.core.domain.valueobject.Document;
import br.com.imperiosites.crm.shared.enums.CompanyStatus;
import br.com.imperiosites.crm.shared.enums.DocumentType;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "companies", indexes = {
    @Index(name = "idx_company_tenant", columnList = "tenantId"),
    @Index(name = "idx_company_document", columnList = "documentNumber")
})
public class CompanyEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;

    @Column(nullable = false, length = 200)
    private String tradeName;

    @Column(length = 200)
    private String legalName;

    @Column(length = 20)
    private String documentNumber;

    @Enumerated(EnumType.STRING)
    @Column(length = 10)
    private DocumentType documentType;

    @Column(length = 255)
    private String email;

    @Column(length = 20)
    private String phone;

    @Column(length = 500)
    private String website;

    @Column(length = 255)
    private String addressStreet;

    @Column(length = 20)
    private String addressNumber;

    @Column(length = 100)
    private String addressComplement;

    @Column(length = 100)
    private String addressNeighborhood;

    @Column(length = 100)
    private String addressCity;

    @Column(length = 50)
    private String addressState;

    @Column(length = 10)
    private String addressZipCode;

    @Column(length = 50)
    private String addressCountry;

    @Column(length = 100)
    private String category;

    @ElementCollection
    @CollectionTable(name = "company_tags", joinColumns = @JoinColumn(name = "company_id"))
    @Column(name = "tag", length = 50)
    private Set<String> tags = new HashSet<>();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CompanyStatus status;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    public CompanyEntity() {}

    public CompanyEntity(Company company) {
        this.id = company.id();
        this.tenantId = company.tenantId();
        this.tradeName = company.tradeName();
        this.legalName = company.legalName();
        if (company.document() != null) {
            this.documentNumber = company.document().unformatted();
            this.documentType = company.document().type();
        }
        this.email = company.email();
        this.phone = company.phone();
        this.website = company.website();
        if (company.address() != null) {
            this.addressStreet = company.address().street();
            this.addressNumber = company.address().number();
            this.addressComplement = company.address().complement();
            this.addressNeighborhood = company.address().neighborhood();
            this.addressCity = company.address().city();
            this.addressState = company.address().state();
            this.addressZipCode = company.address().zipCode();
            this.addressCountry = company.address().country();
        }
        this.category = company.category();
        this.tags = new HashSet<>(company.tags());
        this.status = company.status();
    }

    public Company toDomain() {
        Address address = null;
        if (addressStreet != null) {
            address = new Address(addressStreet, addressNumber, addressComplement,
                    addressNeighborhood, addressCity, addressState, addressZipCode,
                    addressCountry, null, null);
        }
        Document doc = null;
        if (documentNumber != null && documentType != null) {
            doc = new Document(documentNumber, documentType);
        }
        return new Company(id, tenantId, tradeName, legalName, doc, email, phone,
                website, address, category, Set.copyOf(tags), status, createdAt, updatedAt);
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getTenantId() { return tenantId; }
    public void setTenantId(UUID tenantId) { this.tenantId = tenantId; }
    public String getTradeName() { return tradeName; }
    public void setTradeName(String tradeName) { this.tradeName = tradeName; }
    public String getLegalName() { return legalName; }
    public void setLegalName(String legalName) { this.legalName = legalName; }
    public String getDocumentNumber() { return documentNumber; }
    public void setDocumentNumber(String documentNumber) { this.documentNumber = documentNumber; }
    public DocumentType getDocumentType() { return documentType; }
    public void setDocumentType(DocumentType documentType) { this.documentType = documentType; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getWebsite() { return website; }
    public void setWebsite(String website) { this.website = website; }
    public String getAddressStreet() { return addressStreet; }
    public void setAddressStreet(String addressStreet) { this.addressStreet = addressStreet; }
    public String getAddressNumber() { return addressNumber; }
    public void setAddressNumber(String addressNumber) { this.addressNumber = addressNumber; }
    public String getAddressComplement() { return addressComplement; }
    public void setAddressComplement(String addressComplement) { this.addressComplement = addressComplement; }
    public String getAddressNeighborhood() { return addressNeighborhood; }
    public void setAddressNeighborhood(String addressNeighborhood) { this.addressNeighborhood = addressNeighborhood; }
    public String getAddressCity() { return addressCity; }
    public void setAddressCity(String addressCity) { this.addressCity = addressCity; }
    public String getAddressState() { return addressState; }
    public void setAddressState(String addressState) { this.addressState = addressState; }
    public String getAddressZipCode() { return addressZipCode; }
    public void setAddressZipCode(String addressZipCode) { this.addressZipCode = addressZipCode; }
    public String getAddressCountry() { return addressCountry; }
    public void setAddressCountry(String addressCountry) { this.addressCountry = addressCountry; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public Set<String> getTags() { return tags; }
    public void setTags(Set<String> tags) { this.tags = tags; }
    public CompanyStatus getStatus() { return status; }
    public void setStatus(CompanyStatus status) { this.status = status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
