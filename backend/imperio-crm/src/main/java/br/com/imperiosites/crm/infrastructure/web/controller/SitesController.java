package br.com.imperiosites.crm.infrastructure.web.controller;

import br.com.imperiosites.crm.core.domain.entity.ClientSite;
import br.com.imperiosites.crm.core.usecase.SitesUseCase;
import br.com.imperiosites.crm.infrastructure.web.dto.request.SitesRequest;
import br.com.imperiosites.crm.infrastructure.web.dto.response.SitesResponse;
import br.com.imperiosites.crm.shared.enums.SiteStatus;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Tag(name = "Sites")
@RestController
@RequestMapping("/api/sites")
@PreAuthorize("isAuthenticated()")
public class SitesController {

    private final SitesUseCase sitesUseCase;

    public SitesController(SitesUseCase sitesUseCase) {
        this.sitesUseCase = sitesUseCase;
    }

    @Operation(summary = "List all sites with optional status filter")
    @GetMapping
    public ResponseEntity<List<SitesResponse.SiteResponse>> list(
            @RequestParam(required = false) SiteStatus status) {
        var sites = sitesUseCase.list(status).stream()
                .map(SitesResponse.SiteResponse::from)
                .toList();
        return ResponseEntity.ok(sites);
    }

    @Operation(summary = "Get dashboard counts")
    @GetMapping("/dashboard")
    public ResponseEntity<SitesResponse.SitesDashboardResponse> dashboard() {
        var data = sitesUseCase.getDashboard();
        return ResponseEntity.ok(SitesResponse.SitesDashboardResponse.from(data));
    }

    @Operation(summary = "Get site by id")
    @GetMapping("/{id}")
    public ResponseEntity<SitesResponse.SiteResponse> getById(@PathVariable UUID id) {
        var site = sitesUseCase.getById(id);
        return ResponseEntity.ok(SitesResponse.SiteResponse.from(site));
    }

    @Operation(summary = "Create a new site")
    @PostMapping
    public ResponseEntity<SitesResponse.SiteResponse> create(@RequestBody SitesRequest.CreateSiteRequest req) {
        var tenantId = UUID.fromString(
                String.valueOf(br.com.imperiosites.crm.infrastructure.multitenant.TenantContext.getTenantId()));
        var site = new ClientSite(
                UUID.randomUUID(), tenantId, req.companyId(), req.domain(),
                req.hostingProvider(), req.hostingPlan(), req.sslExpiresAt(),
                req.domainExpiresAt(), false, false, req.cmsType(),
                null, SiteStatus.ACTIVE, req.notes(),
                LocalDateTime.now(), LocalDateTime.now());
        var created = sitesUseCase.create(site);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(SitesResponse.SiteResponse.from(created));
    }

    @Operation(summary = "Update a site")
    @PutMapping("/{id}")
    public ResponseEntity<SitesResponse.SiteResponse> update(
            @PathVariable UUID id,
            @RequestBody SitesRequest.UpdateSiteRequest req) {
        var site = new ClientSite(
                null, null, req.companyId(), req.domain(),
                req.hostingProvider(), req.hostingPlan(), req.sslExpiresAt(),
                req.domainExpiresAt(), req.backupEnabled(), req.monitoringEnabled(),
                req.cmsType(), req.technologies(), req.status(), req.notes(),
                null, null);
        var updated = sitesUseCase.update(id, site);
        return ResponseEntity.ok(SitesResponse.SiteResponse.from(updated));
    }

    @Operation(summary = "Delete a site")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        sitesUseCase.delete(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "List sites by company")
    @GetMapping("/by-company/{companyId}")
    public ResponseEntity<List<SitesResponse.SiteResponse>> getByCompany(@PathVariable UUID companyId) {
        var sites = sitesUseCase.getSitesByCompany(companyId).stream()
                .map(SitesResponse.SiteResponse::from)
                .toList();
        return ResponseEntity.ok(sites);
    }

    @Operation(summary = "Check SSL status for a site")
    @PostMapping("/{id}/check-ssl")
    public ResponseEntity<SitesResponse.SiteResponse> checkSsl(@PathVariable UUID id) {
        var site = sitesUseCase.checkSslStatus(id);
        return ResponseEntity.ok(SitesResponse.SiteResponse.from(site));
    }

    @Operation(summary = "Toggle monitoring for a site")
    @PostMapping("/{id}/monitoring")
    public ResponseEntity<SitesResponse.SiteResponse> toggleMonitoring(@PathVariable UUID id) {
        var site = sitesUseCase.enableMonitoring(id);
        return ResponseEntity.ok(SitesResponse.SiteResponse.from(site));
    }

    @Operation(summary = "Toggle backup for a site")
    @PostMapping("/{id}/backup")
    public ResponseEntity<SitesResponse.SiteResponse> toggleBackup(
            @PathVariable UUID id,
            @RequestParam boolean enabled) {
        var site = sitesUseCase.toggleBackup(id, enabled);
        return ResponseEntity.ok(SitesResponse.SiteResponse.from(site));
    }
}
