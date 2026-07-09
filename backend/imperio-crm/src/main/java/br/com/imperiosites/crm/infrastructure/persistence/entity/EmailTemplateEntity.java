package br.com.imperiosites.crm.infrastructure.persistence.entity;

import br.com.imperiosites.crm.core.domain.entity.EmailTemplate;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "email_templates", indexes = {
    @Index(name = "idx_email_templates_tenant", columnList = "tenantId")
})
public class EmailTemplateEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false, length = 500)
    private String subject;

    @Column(name = "body_html", columnDefinition = "TEXT")
    private String bodyHtml;

    @Column(name = "body_text", columnDefinition = "TEXT")
    private String bodyText;

    @Column(length = 100)
    private String category;

    @Column(columnDefinition = "TEXT")
    private String variables;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public EmailTemplateEntity() {}

    public EmailTemplateEntity(EmailTemplate template) {
        this.id = template.id();
        this.tenantId = template.tenantId();
        this.name = template.name();
        this.description = template.description();
        this.subject = template.subject();
        this.bodyHtml = template.bodyHtml();
        this.bodyText = template.bodyText();
        this.category = template.category();
        this.variables = template.variables() != null ? String.join(",", template.variables()) : null;
    }

    public EmailTemplate toDomain() {
        List<String> vars = new ArrayList<>();
        if (variables != null && !variables.isBlank()) {
            vars = List.of(variables.split(","));
        }
        return new EmailTemplate(id, tenantId, name, description, subject, bodyHtml,
                bodyText, category, vars, createdAt, updatedAt);
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getTenantId() { return tenantId; }
    public void setTenantId(UUID tenantId) { this.tenantId = tenantId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }
    public String getBodyHtml() { return bodyHtml; }
    public void setBodyHtml(String bodyHtml) { this.bodyHtml = bodyHtml; }
    public String getBodyText() { return bodyText; }
    public void setBodyText(String bodyText) { this.bodyText = bodyText; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getVariables() { return variables; }
    public void setVariables(String variables) { this.variables = variables; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
