package br.com.imperiosites.crm.core.domain.event;

import java.time.LocalDateTime;
import java.util.UUID;

public record TenantCreatedEvent(
        UUID eventId,
        UUID tenantId,
        String name,
        String email,
        LocalDateTime occurredAt
) implements DomainEvent {
    public TenantCreatedEvent(UUID tenantId, String name, String email) {
        this(UUID.randomUUID(), tenantId, name, email, LocalDateTime.now());
    }

    @Override
    public String eventType() {
        return "tenant.created";
    }
}
