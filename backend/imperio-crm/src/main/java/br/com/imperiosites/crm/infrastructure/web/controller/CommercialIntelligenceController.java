package br.com.imperiosites.crm.infrastructure.web.controller;

import br.com.imperiosites.crm.core.usecase.CommercialIntelligenceUseCase;
import br.com.imperiosites.crm.core.usecase.CommercialIntelligenceUseCase.AnalysisResult;
import br.com.imperiosites.crm.infrastructure.web.dto.request.CommercialRequest.AnalyzeSiteRequest;
import br.com.imperiosites.crm.infrastructure.web.dto.response.CommercialResponse.AnalysisHistoryResponse;
import br.com.imperiosites.crm.infrastructure.web.dto.response.CommercialResponse.SiteAnalysisResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Tag(name = "Inteligência Comercial")
@RestController
@RequestMapping("/api/commercial-intelligence")
@PreAuthorize("isAuthenticated()")
public class CommercialIntelligenceController {

    private final CommercialIntelligenceUseCase useCase;

    public CommercialIntelligenceController(CommercialIntelligenceUseCase useCase) {
        this.useCase = useCase;
    }

    @Operation(summary = "Analyze a website and generate a commercial proposal")
    @PostMapping("/analyze")
    public ResponseEntity<SiteAnalysisResponse> analyzeSite(@Valid @RequestBody AnalyzeSiteRequest request) {
        AnalysisResult result = useCase.analyzeSite(request.url(), request.companyId());
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(result));
    }

    @Operation(summary = "List all site analyses for the current tenant")
    @GetMapping("/history")
    public ResponseEntity<List<AnalysisHistoryResponse>> getHistory() {
        var analyses = useCase.getAnalysisHistory().stream()
                .map(a -> new AnalysisHistoryResponse(
                        a.id(), a.url(), a.visualScore(),
                        a.seoScore(), a.performanceScore(), a.createdAt()))
                .toList();
        return ResponseEntity.ok(analyses);
    }

    @Operation(summary = "Get a specific site analysis by ID")
    @GetMapping("/{id}")
    public ResponseEntity<SiteAnalysisResponse> getAnalysis(@PathVariable UUID id) {
        var analysis = useCase.getAnalysisById(id);
        return ResponseEntity.ok(toResponse(new AnalysisResult(analysis, null)));
    }

    @Operation(summary = "Get the commercial proposal text for an analysis")
    @GetMapping("/{id}/proposal")
    public ResponseEntity<String> getProposal(@PathVariable UUID id) {
        var analysis = useCase.getAnalysisById(id);
        return ResponseEntity.ok()
                .contentType(MediaType.TEXT_PLAIN)
                .body(analysis.suggestions());
    }

    private SiteAnalysisResponse toResponse(AnalysisResult result) {
        var a = result.analysis();
        return new SiteAnalysisResponse(
                a.id(), a.url(), a.visualScore(), a.performanceScore(),
                a.seoScore(), a.accessibilityScore(), a.responsivenessScore(),
                a.sslValid(), a.technologiesFound(), a.cmsDetected(),
                a.hostingDetected(), a.suggestions(), a.estimatedCost(),
                a.createdAt(), result.proposal()
        );
    }
}
