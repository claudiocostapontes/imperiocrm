package br.com.imperiosites.crm.infrastructure.web.controller;

import br.com.imperiosites.crm.core.domain.entity.Company;
import br.com.imperiosites.crm.core.domain.valueobject.Document;
import br.com.imperiosites.crm.infrastructure.multitenant.TenantContext;
import br.com.imperiosites.crm.infrastructure.persistence.entity.CompanyEntity;
import br.com.imperiosites.crm.infrastructure.persistence.repository.CompanyJpaRepository;
import br.com.imperiosites.crm.infrastructure.web.dto.request.CompanyRequest.CreateCompanyRequest;
import br.com.imperiosites.crm.infrastructure.web.dto.request.CompanyRequest.UpdateCompanyRequest;
import br.com.imperiosites.crm.shared.exception.NotFoundException;
import com.opencsv.CSVWriter;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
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

import java.io.StringWriter;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Tag(name = "Companies")
@RestController
@RequestMapping("/api/companies")
@PreAuthorize("isAuthenticated()")
public class CompanyController {

    private final CompanyJpaRepository companyRepository;

    public CompanyController(CompanyJpaRepository companyRepository) {
        this.companyRepository = companyRepository;
    }

    @Operation(summary = "List all companies for the current tenant")
    @GetMapping
    public ResponseEntity<List<Company>> listAll() {
        var tenantId = getTenantId();
        return ResponseEntity.ok(
                companyRepository.findByTenantId(tenantId).stream()
                        .map(CompanyEntity::toDomain)
                        .toList()
        );
    }

    @Operation(summary = "Get a company by id")
    @GetMapping("/{id}")
    public ResponseEntity<Company> getById(@PathVariable UUID id) {
        var entity = companyRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Company", id));
        return ResponseEntity.ok(entity.toDomain());
    }

    @Operation(summary = "Create a new company")
    @PostMapping
    public ResponseEntity<Company> create(@Valid @RequestBody CreateCompanyRequest request) {
        var tenantId = getTenantId();

        Document document = null;
        if (request.documentNumber() != null && request.documentType() != null) {
            document = new Document(request.documentNumber(), request.documentType());
        }

        var company = new Company(
                UUID.randomUUID(),
                tenantId,
                request.tradeName(),
                request.legalName(),
                document,
                request.email(),
                request.phone(),
                request.website(),
                null,
                request.category(),
                request.tags() != null ? request.tags() : Set.of(),
                null,
                LocalDateTime.now(),
                LocalDateTime.now()
        );

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(companyRepository.save(new CompanyEntity(company)).toDomain());
    }

    @Operation(summary = "Update a company")
    @PutMapping("/{id}")
    public ResponseEntity<Company> update(@PathVariable UUID id, @Valid @RequestBody UpdateCompanyRequest request) {
        var entity = companyRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Company", id));

        var existing = entity.toDomain();
        var tenantId = getTenantId();

        Document document = existing.document();
        if (request.documentNumber() != null && request.documentType() != null) {
            document = new Document(request.documentNumber(), request.documentType());
        } else if (request.documentNumber() != null) {
            document = new Document(request.documentNumber(), existing.document().type());
        }

        var updated = new Company(
                existing.id(),
                tenantId,
                request.tradeName() != null ? request.tradeName() : existing.tradeName(),
                request.legalName() != null ? request.legalName() : existing.legalName(),
                document,
                request.email() != null ? request.email() : existing.email(),
                request.phone() != null ? request.phone() : existing.phone(),
                request.website() != null ? request.website() : existing.website(),
                existing.address(),
                request.category() != null ? request.category() : existing.category(),
                request.tags() != null ? request.tags() : existing.tags(),
                existing.status(),
                existing.createdAt(),
                LocalDateTime.now()
        );

        return ResponseEntity.ok(companyRepository.save(new CompanyEntity(updated)).toDomain());
    }

    @Operation(summary = "Delete a company")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        var entity = companyRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Company", id));
        companyRepository.delete(entity);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Export companies to CSV")
    @GetMapping("/export")
    public ResponseEntity<String> exportCsv() {
        var tenantId = getTenantId();
        var companies = companyRepository.findByTenantId(tenantId);

        var stringWriter = new StringWriter();
        try (var csvWriter = new CSVWriter(stringWriter)) {
            csvWriter.writeNext(new String[]{"ID", "Trade Name", "Legal Name", "Document", "Email",
                    "Phone", "Website", "Category", "Status", "Created At"});

            for (var entity : companies) {
                var domain = entity.toDomain();
                csvWriter.writeNext(new String[]{
                        domain.id().toString(),
                        domain.tradeName(),
                        domain.legalName(),
                        domain.document() != null ? domain.document().unformatted() : "",
                        domain.email() != null ? domain.email() : "",
                        domain.phone() != null ? domain.phone() : "",
                        domain.website() != null ? domain.website() : "",
                        domain.category() != null ? domain.category() : "",
                        domain.status().name(),
                        domain.createdAt().toString()
                });
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate CSV", e);
        }

        var headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType("text/csv"));
        headers.setContentDispositionFormData("attachment", "companies.csv");

        return ResponseEntity.ok().headers(headers).body(stringWriter.toString());
    }

    private UUID getTenantId() {
        var tid = TenantContext.getTenantId();
        if (tid == null) throw new NotFoundException("Tenant context not found");
        return UUID.fromString(String.valueOf(tid));
    }
}
