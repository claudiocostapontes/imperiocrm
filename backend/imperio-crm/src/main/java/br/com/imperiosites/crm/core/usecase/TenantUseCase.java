package br.com.imperiosites.crm.core.usecase;

import br.com.imperiosites.crm.core.domain.entity.Tenant;
import br.com.imperiosites.crm.core.domain.repository.TenantRepository;
import br.com.imperiosites.crm.core.domain.valueobject.Document;
import br.com.imperiosites.crm.infrastructure.multitenant.TenantContext;
import br.com.imperiosites.crm.shared.enums.DocumentType;
import br.com.imperiosites.crm.shared.exception.NotFoundException;
import jakarta.validation.constraints.Email;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@Transactional
public class TenantUseCase {

    private final TenantRepository tenantRepository;

    public TenantUseCase(TenantRepository tenantRepository) {
        this.tenantRepository = tenantRepository;
    }

    public Tenant getCurrentTenant() {
        var tenantId = TenantContext.getTenantId();
        if (tenantId == null) {
            throw new NotFoundException("Tenant context not found");
        }
        return tenantRepository.findById(UUID.fromString(String.valueOf(tenantId)))
                .orElseThrow(() -> new NotFoundException("Tenant", tenantId));
    }

    public Tenant updateTenant(UpdateTenantRequest request) {
        var tenant = getCurrentTenant();

        var name = request.name() != null ? request.name() : tenant.name();
        var slug = tenant.slug();
        if (request.name() != null && !request.name().equals(tenant.name())) {
            slug = generateSlug(request.name());
        }

        Document document = tenant.document();
        if (request.documentNumber() != null && request.documentType() != null) {
            document = new Document(request.documentNumber(), request.documentType());
        }

        var updated = new Tenant(
                tenant.id(),
                name,
                slug,
                document,
                request.email() != null ? request.email() : tenant.email(),
                request.phone() != null ? request.phone() : tenant.phone(),
                tenant.status(),
                request.subscriptionPlan() != null ? request.subscriptionPlan() : tenant.subscriptionPlan(),
                tenant.trialEndsAt(),
                tenant.createdAt(),
                LocalDateTime.now()
        );

        return tenantRepository.save(updated);
    }

    public Tenant getTenantSettings() {
        return getCurrentTenant();
    }

    private String generateSlug(String name) {
        return name.toLowerCase()
                .replaceAll("[^a-z0-9\\-]", "-")
                .replaceAll("-{2,}", "-")
                .replaceAll("^-|-$", "");
    }

    public record UpdateTenantRequest(
            String name,
            @Email String email,
            String phone,
            String documentNumber,
            DocumentType documentType,
            String subscriptionPlan
    ) {}
}
