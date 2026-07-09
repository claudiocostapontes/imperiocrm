package br.com.imperiosites.crm.infrastructure.persistence.entity;

import br.com.imperiosites.crm.core.domain.entity.WhatsAppTemplate;
import br.com.imperiosites.crm.core.domain.entity.WhatsAppTemplate.TemplateStatus;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "whatsapp_templates", indexes = {
    @Index(name = "idx_wp_templates_tenant", columnList = "tenantId")
})
public class WhatsAppTemplateEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 10)
    private String language;

    @Column(length = 50)
    private String category;

    @Column(name = "body_content", nullable = false, columnDefinition = "TEXT")
    private String bodyContent;

    @Column(name = "header_content", length = 200)
    private String headerContent;

    @Column(name = "footer_content", length = 200)
    private String footerContent;

    @Column(name = "button_type", length = 50)
    private String buttonType;

    @Column(name = "wa_template_id", length = 255)
    private String waTemplateId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TemplateStatus status;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public WhatsAppTemplateEntity() {}

    public WhatsAppTemplateEntity(WhatsAppTemplate template) {
        this.id = template.id();
        this.tenantId = template.tenantId();
        this.name = template.name();
        this.language = template.language();
        this.category = template.category();
        this.bodyContent = template.bodyContent();
        this.headerContent = template.headerContent();
        this.footerContent = template.footerContent();
        this.buttonType = template.buttonType();
        this.waTemplateId = template.waTemplateId();
        this.status = template.status();
    }

    public WhatsAppTemplate toDomain() {
        return new WhatsAppTemplate(id, tenantId, name, language, category,
                bodyContent, headerContent, footerContent, buttonType,
                waTemplateId, status, createdAt, updatedAt);
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getTenantId() { return tenantId; }
    public void setTenantId(UUID tenantId) { this.tenantId = tenantId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getLanguage() { return language; }
    public void setLanguage(String language) { this.language = language; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getBodyContent() { return bodyContent; }
    public void setBodyContent(String bodyContent) { this.bodyContent = bodyContent; }
    public String getHeaderContent() { return headerContent; }
    public void setHeaderContent(String headerContent) { this.headerContent = headerContent; }
    public String getFooterContent() { return footerContent; }
    public void setFooterContent(String footerContent) { this.footerContent = footerContent; }
    public String getButtonType() { return buttonType; }
    public void setButtonType(String buttonType) { this.buttonType = buttonType; }
    public String getWaTemplateId() { return waTemplateId; }
    public void setWaTemplateId(String waTemplateId) { this.waTemplateId = waTemplateId; }
    public TemplateStatus getStatus() { return status; }
    public void setStatus(TemplateStatus status) { this.status = status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
