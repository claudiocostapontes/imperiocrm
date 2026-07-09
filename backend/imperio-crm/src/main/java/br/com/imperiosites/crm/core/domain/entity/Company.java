package br.com.imperiosites.crm.core.domain.entity;

import br.com.imperiosites.crm.core.domain.valueobject.Address;
import br.com.imperiosites.crm.core.domain.valueobject.Document;
import br.com.imperiosites.crm.shared.enums.CompanyStatus;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;

public record Company(
        UUID id,
        UUID tenantId,
        String tradeName,
        String legalName,
        Document document,
        String email,
        String phone,
        String website,
        Address address,
        String category,
        Set<String> tags,
        CompanyStatus status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public Company {
        if (tradeName == null || tradeName.isBlank()) throw new IllegalArgumentException("tradeName cannot be blank");
        if (tenantId == null) throw new IllegalArgumentException("tenantId cannot be null");
        if (tags == null) tags = Set.of();
        if (status == null) status = CompanyStatus.ACTIVE;
    }
}
