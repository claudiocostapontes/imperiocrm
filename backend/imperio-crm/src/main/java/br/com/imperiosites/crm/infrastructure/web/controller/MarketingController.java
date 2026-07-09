package br.com.imperiosites.crm.infrastructure.web.controller;

import br.com.imperiosites.crm.core.usecase.MarketingUseCase;
import br.com.imperiosites.crm.infrastructure.email.TrackingPixelService;
import br.com.imperiosites.crm.infrastructure.persistence.entity.PersonEntity;
import br.com.imperiosites.crm.infrastructure.web.dto.request.MarketingRequest.*;
import br.com.imperiosites.crm.infrastructure.web.dto.response.MarketingResponse.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

@Tag(name = "Marketing")
@RestController
@RequestMapping("/api/marketing")
@PreAuthorize("isAuthenticated()")
public class MarketingController {

    private final MarketingUseCase marketingUseCase;
    private final TrackingPixelService trackingPixelService;

    public MarketingController(MarketingUseCase marketingUseCase, TrackingPixelService trackingPixelService) {
        this.marketingUseCase = marketingUseCase;
        this.trackingPixelService = trackingPixelService;
    }

    @Operation(summary = "Create a new campaign")
    @PostMapping("/campaigns")
    public ResponseEntity<CampaignResponse> createCampaign(@Valid @RequestBody CreateCampaignRequest request) {
        var campaign = marketingUseCase.createCampaign(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(CampaignResponse.from(campaign));
    }

    @Operation(summary = "List all campaigns")
    @GetMapping("/campaigns")
    public ResponseEntity<List<CampaignResponse>> listCampaigns() {
        var campaigns = marketingUseCase.getCampaigns();
        return ResponseEntity.ok(campaigns.stream().map(CampaignResponse::from).toList());
    }

    @Operation(summary = "Get campaign by id")
    @GetMapping("/campaigns/{id}")
    public ResponseEntity<CampaignResponse> getCampaign(@PathVariable UUID id) {
        var campaign = marketingUseCase.getCampaignById(id);
        return ResponseEntity.ok(CampaignResponse.from(campaign));
    }

    @Operation(summary = "Update a campaign")
    @PutMapping("/campaigns/{id}")
    public ResponseEntity<CampaignResponse> updateCampaign(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateCampaignRequest request) {
        var campaign = marketingUseCase.updateCampaign(id, request);
        return ResponseEntity.ok(CampaignResponse.from(campaign));
    }

    @Operation(summary = "Send a campaign")
    @PostMapping("/campaigns/{id}/send")
    public ResponseEntity<Void> sendCampaign(@PathVariable UUID id) {
        marketingUseCase.sendCampaign(id);
        return ResponseEntity.accepted().build();
    }

    @Operation(summary = "Pause a campaign")
    @PostMapping("/campaigns/{id}/pause")
    public ResponseEntity<Void> pauseCampaign(@PathVariable UUID id) {
        marketingUseCase.pauseCampaign(id);
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "Get campaign statistics")
    @GetMapping("/campaigns/{id}/stats")
    public ResponseEntity<CampaignStatsResponse> getCampaignStats(@PathVariable UUID id) {
        var stats = marketingUseCase.getCampaignStats(id);
        return ResponseEntity.ok(stats);
    }

    @Operation(summary = "Create an email template")
    @PostMapping("/templates")
    public ResponseEntity<TemplateResponse> createTemplate(@Valid @RequestBody CreateTemplateRequest request) {
        var template = marketingUseCase.createTemplate(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(TemplateResponse.from(template));
    }

    @Operation(summary = "List all email templates")
    @GetMapping("/templates")
    public ResponseEntity<List<TemplateResponse>> listTemplates() {
        var templates = marketingUseCase.getTemplates();
        return ResponseEntity.ok(templates.stream().map(TemplateResponse::from).toList());
    }

    @Operation(summary = "Update an email template")
    @PutMapping("/templates/{id}")
    public ResponseEntity<TemplateResponse> updateTemplate(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateTemplateRequest request) {
        var template = marketingUseCase.updateTemplate(id, request);
        return ResponseEntity.ok(TemplateResponse.from(template));
    }

    @Operation(summary = "Delete an email template")
    @DeleteMapping("/templates/{id}")
    public ResponseEntity<Void> deleteTemplate(@PathVariable UUID id) {
        marketingUseCase.deleteTemplate(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Import contacts from file")
    @PostMapping("/import")
    public ResponseEntity<ImportResponse> importContacts(
            @RequestParam UUID companyId,
            @RequestParam("file") MultipartFile file,
            @RequestParam(defaultValue = "csv") String fileType) {
        var result = marketingUseCase.importContacts(companyId, file, fileType);
        return ResponseEntity.ok(new ImportResponse(
                result.totalRows(), result.importedCount(), result.skippedCount(), result.errors()));
    }

    @Operation(summary = "Segment contacts by criteria")
    @PostMapping("/segment")
    public ResponseEntity<List<PersonEntity>> segmentContacts(@Valid @RequestBody SegmentRequest request) {
        var contacts = marketingUseCase.segmentContacts(request);
        return ResponseEntity.ok(contacts);
    }

    @GetMapping(value = "/track/open/{campaignId}/{recipientId}", produces = MediaType.IMAGE_GIF_VALUE)
    public void trackOpen(@PathVariable UUID campaignId, @PathVariable UUID recipientId,
                          HttpServletResponse response) throws IOException {
        trackingPixelService.trackOpen(campaignId, recipientId);
        byte[] pixel = new byte[]{
                0x47, 0x49, 0x46, 0x38, 0x39, 0x61, 0x01, 0x00,
                0x01, 0x00, (byte) 0x80, 0x00, 0x00, (byte) 0xFF,
                (byte) 0xFF, (byte) 0xFF, 0x00, 0x00, 0x00, 0x21,
                (byte) 0xF9, 0x04, 0x01, 0x00, 0x00, 0x00, 0x00,
                0x2C, 0x00, 0x00, 0x00, 0x00, 0x01, 0x00, 0x01,
                0x00, 0x00, 0x02, 0x02, 0x44, 0x01, 0x00, 0x3B
        };
        response.setContentType(MediaType.IMAGE_GIF_VALUE);
        response.getOutputStream().write(pixel);
        response.getOutputStream().flush();
    }

    @GetMapping("/track/click/{campaignId}/{recipientId}")
    public void trackClick(@PathVariable UUID campaignId, @PathVariable UUID recipientId,
                           @RequestParam String url, HttpServletResponse response) throws IOException {
        trackingPixelService.trackClick(campaignId, recipientId);
        response.sendRedirect(url);
    }

}
