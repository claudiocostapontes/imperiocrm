package br.com.imperiosites.crm.core.domain.entity;

import br.com.imperiosites.crm.core.domain.valueobject.Address;
import br.com.imperiosites.crm.core.domain.valueobject.Document;
import br.com.imperiosites.crm.shared.enums.PersonStatus;
import br.com.imperiosites.crm.shared.enums.Gender;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;

public record Person(
        UUID id,
        UUID tenantId,
        UUID companyId,
        String name,
        String email,
        String phone,
        String mobile,
        Document document,
        LocalDate birthDate,
        Gender gender,
        String position,
        String department,
        Address address,
        String avatarUrl,
        Set<String> tags,
        String notes,
        PersonStatus status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public Person {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("name cannot be blank");
        if (tenantId == null) throw new IllegalArgumentException("tenantId cannot be null");
        if (tags == null) tags = Set.of();
        if (status == null) status = PersonStatus.ACTIVE;
    }
}
