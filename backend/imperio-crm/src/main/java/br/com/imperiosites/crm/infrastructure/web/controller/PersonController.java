package br.com.imperiosites.crm.infrastructure.web.controller;

import br.com.imperiosites.crm.core.domain.entity.Person;
import br.com.imperiosites.crm.core.domain.valueobject.Document;
import br.com.imperiosites.crm.infrastructure.multitenant.TenantContext;
import br.com.imperiosites.crm.infrastructure.persistence.entity.PersonEntity;
import br.com.imperiosites.crm.infrastructure.persistence.repository.PersonJpaRepository;
import br.com.imperiosites.crm.shared.enums.DocumentType;
import br.com.imperiosites.crm.shared.enums.Gender;
import br.com.imperiosites.crm.shared.enums.PersonStatus;
import br.com.imperiosites.crm.shared.exception.NotFoundException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Tag(name = "People")
@RestController
@RequestMapping("/api/people")
@PreAuthorize("isAuthenticated()")
public class PersonController {

    private final PersonJpaRepository personRepository;

    public PersonController(PersonJpaRepository personRepository) {
        this.personRepository = personRepository;
    }

    @Operation(summary = "List all people for the current tenant")
    @GetMapping
    public ResponseEntity<List<Person>> listAll() {
        var tenantId = getTenantId();
        return ResponseEntity.ok(
                personRepository.findByTenantId(tenantId).stream()
                        .map(PersonEntity::toDomain)
                        .toList()
        );
    }

    @Operation(summary = "Get a person by id")
    @GetMapping("/{id}")
    public ResponseEntity<Person> getById(@PathVariable UUID id) {
        var entity = personRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Person", id));
        return ResponseEntity.ok(entity.toDomain());
    }

    @Operation(summary = "Get people by company")
    @GetMapping("/by-company/{companyId}")
    public ResponseEntity<List<Person>> getByCompany(@PathVariable UUID companyId) {
        return ResponseEntity.ok(
                personRepository.findByCompanyId(companyId).stream()
                        .map(PersonEntity::toDomain)
                        .toList()
        );
    }

    @Operation(summary = "Create a new person")
    @PostMapping
    public ResponseEntity<Person> create(@Valid @RequestBody CreatePersonRequest request) {
        var tenantId = getTenantId();

        Document document = null;
        if (request.documentNumber() != null && request.documentType() != null) {
            document = new Document(request.documentNumber(), request.documentType());
        }

        var person = new Person(
                UUID.randomUUID(),
                tenantId,
                request.companyId(),
                request.name(),
                request.email(),
                request.phone(),
                request.mobile(),
                document,
                request.birthDate(),
                request.gender(),
                request.position(),
                request.department(),
                null,
                request.avatarUrl(),
                request.tags() != null ? request.tags() : Set.of(),
                request.notes(),
                PersonStatus.ACTIVE,
                LocalDateTime.now(),
                LocalDateTime.now()
        );

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(personRepository.save(new PersonEntity(person)).toDomain());
    }

    @Operation(summary = "Update a person")
    @PutMapping("/{id}")
    public ResponseEntity<Person> update(@PathVariable UUID id, @Valid @RequestBody UpdatePersonRequest request) {
        var entity = personRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Person", id));

        var existing = entity.toDomain();

        Document document = existing.document();
        if (request.documentNumber() != null && request.documentType() != null) {
            document = new Document(request.documentNumber(), request.documentType());
        } else if (request.documentNumber() != null && existing.document() != null) {
            document = new Document(request.documentNumber(), existing.document().type());
        }

        var updated = new Person(
                existing.id(),
                existing.tenantId(),
                request.companyId() != null ? request.companyId() : existing.companyId(),
                request.name() != null ? request.name() : existing.name(),
                request.email() != null ? request.email() : existing.email(),
                request.phone() != null ? request.phone() : existing.phone(),
                request.mobile() != null ? request.mobile() : existing.mobile(),
                document,
                request.birthDate() != null ? request.birthDate() : existing.birthDate(),
                request.gender() != null ? request.gender() : existing.gender(),
                request.position() != null ? request.position() : existing.position(),
                request.department() != null ? request.department() : existing.department(),
                existing.address(),
                request.avatarUrl() != null ? request.avatarUrl() : existing.avatarUrl(),
                request.tags() != null ? request.tags() : existing.tags(),
                request.notes() != null ? request.notes() : existing.notes(),
                existing.status(),
                existing.createdAt(),
                LocalDateTime.now()
        );

        return ResponseEntity.ok(personRepository.save(new PersonEntity(updated)).toDomain());
    }

    @Operation(summary = "Delete a person")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        var entity = personRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Person", id));
        personRepository.delete(entity);
        return ResponseEntity.noContent().build();
    }

    private UUID getTenantId() {
        var tid = TenantContext.getTenantId();
        if (tid == null) throw new NotFoundException("Tenant context not found");
        return UUID.fromString(String.valueOf(tid));
    }

    public record CreatePersonRequest(
            @NotBlank String name,
            @Email String email,
            String phone,
            String mobile,
            String documentNumber,
            DocumentType documentType,
            LocalDate birthDate,
            Gender gender,
            String position,
            String department,
            String avatarUrl,
            Set<String> tags,
            String notes,
            UUID companyId
    ) {}

    public record UpdatePersonRequest(
            String name,
            @Email String email,
            String phone,
            String mobile,
            String documentNumber,
            DocumentType documentType,
            LocalDate birthDate,
            Gender gender,
            String position,
            String department,
            String avatarUrl,
            Set<String> tags,
            String notes,
            UUID companyId
    ) {}
}
