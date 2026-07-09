package br.com.imperiosites.crm.infrastructure.persistence.entity;

import br.com.imperiosites.crm.core.domain.entity.Person;
import br.com.imperiosites.crm.core.domain.valueobject.Address;
import br.com.imperiosites.crm.core.domain.valueobject.Document;
import br.com.imperiosites.crm.shared.enums.DocumentType;
import br.com.imperiosites.crm.shared.enums.Gender;
import br.com.imperiosites.crm.shared.enums.PersonStatus;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "people", indexes = {
    @Index(name = "idx_person_tenant", columnList = "tenantId"),
    @Index(name = "idx_person_company", columnList = "companyId")
})
public class PersonEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;

    @Column(name = "company_id")
    private UUID companyId;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(length = 255)
    private String email;

    @Column(length = 20)
    private String phone;

    @Column(length = 20)
    private String mobile;

    @Column(length = 20)
    private String documentNumber;

    @Enumerated(EnumType.STRING)
    @Column(length = 10)
    private DocumentType documentType;

    private LocalDate birthDate;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private Gender gender;

    @Column(length = 100)
    private String position;

    @Column(length = 100)
    private String department;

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

    @Column(length = 500)
    private String avatarUrl;

    @ElementCollection
    @CollectionTable(name = "person_tags", joinColumns = @JoinColumn(name = "person_id"))
    @Column(name = "tag", length = 50)
    private Set<String> tags = new HashSet<>();

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PersonStatus status;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @Column(nullable = false)
    private boolean active = true;

    public PersonEntity() {}

    public PersonEntity(Person person) {
        this.id = person.id();
        this.tenantId = person.tenantId();
        this.companyId = person.companyId();
        this.name = person.name();
        this.email = person.email();
        this.phone = person.phone();
        this.mobile = person.mobile();
        if (person.document() != null) {
            this.documentNumber = person.document().unformatted();
            this.documentType = person.document().type();
        }
        this.birthDate = person.birthDate();
        this.gender = person.gender();
        this.position = person.position();
        this.department = person.department();
        if (person.address() != null) {
            this.addressStreet = person.address().street();
            this.addressNumber = person.address().number();
            this.addressComplement = person.address().complement();
            this.addressNeighborhood = person.address().neighborhood();
            this.addressCity = person.address().city();
            this.addressState = person.address().state();
            this.addressZipCode = person.address().zipCode();
            this.addressCountry = person.address().country();
        }
        this.avatarUrl = person.avatarUrl();
        this.tags = new HashSet<>(person.tags());
        this.notes = person.notes();
        this.status = person.status();
        this.active = true;
    }

    public Person toDomain() {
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
        return new Person(id, tenantId, companyId, name, email, phone, mobile, doc,
                birthDate, gender, position, department, address, avatarUrl,
                Set.copyOf(tags), notes, status, createdAt, updatedAt);
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getTenantId() { return tenantId; }
    public void setTenantId(UUID tenantId) { this.tenantId = tenantId; }
    public UUID getCompanyId() { return companyId; }
    public void setCompanyId(UUID companyId) { this.companyId = companyId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getMobile() { return mobile; }
    public void setMobile(String mobile) { this.mobile = mobile; }
    public String getDocumentNumber() { return documentNumber; }
    public void setDocumentNumber(String documentNumber) { this.documentNumber = documentNumber; }
    public DocumentType getDocumentType() { return documentType; }
    public void setDocumentType(DocumentType documentType) { this.documentType = documentType; }
    public LocalDate getBirthDate() { return birthDate; }
    public void setBirthDate(LocalDate birthDate) { this.birthDate = birthDate; }
    public Gender getGender() { return gender; }
    public void setGender(Gender gender) { this.gender = gender; }
    public String getPosition() { return position; }
    public void setPosition(String position) { this.position = position; }
    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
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
    public String getAvatarUrl() { return avatarUrl; }
    public void setAvatarUrl(String avatarUrl) { this.avatarUrl = avatarUrl; }
    public Set<String> getTags() { return tags; }
    public void setTags(Set<String> tags) { this.tags = tags; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public PersonStatus getStatus() { return status; }
    public void setStatus(PersonStatus status) { this.status = status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
