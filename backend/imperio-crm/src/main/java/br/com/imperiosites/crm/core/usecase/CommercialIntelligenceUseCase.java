package br.com.imperiosites.crm.core.usecase;

import br.com.imperiosites.crm.core.domain.entity.SiteAnalysis;
import br.com.imperiosites.crm.core.domain.repository.SiteAnalysisRepository;
import br.com.imperiosites.crm.infrastructure.ai.CommercialIntelligenceService;
import br.com.imperiosites.crm.infrastructure.integration.siteanalyzer.SiteAnalysisResult;
import br.com.imperiosites.crm.infrastructure.integration.siteanalyzer.SiteAnalyzerService;
import br.com.imperiosites.crm.infrastructure.multitenant.TenantContext;
import br.com.imperiosites.crm.shared.exception.NotFoundException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class CommercialIntelligenceUseCase {

    private static final Logger log = LoggerFactory.getLogger(CommercialIntelligenceUseCase.class);

    private final SiteAnalyzerService siteAnalyzerService;
    private final CommercialIntelligenceService commercialIntelligenceService;
    private final SiteAnalysisRepository siteAnalysisRepository;
    private final ObjectMapper objectMapper;

    public CommercialIntelligenceUseCase(
            SiteAnalyzerService siteAnalyzerService,
            CommercialIntelligenceService commercialIntelligenceService,
            SiteAnalysisRepository siteAnalysisRepository,
            ObjectMapper objectMapper) {
        this.siteAnalyzerService = siteAnalyzerService;
        this.commercialIntelligenceService = commercialIntelligenceService;
        this.siteAnalysisRepository = siteAnalysisRepository;
        this.objectMapper = objectMapper;
    }

    public AnalysisResult analyzeSite(String url, UUID companyId) {
        var tenantId = getTenantId();

        log.info("Starting site analysis - tenant={}, url={}", tenantId, url);

        SiteAnalysisResult analysisResult = siteAnalyzerService.analyze(url);

        String proposal = commercialIntelligenceService.generateProposal(analysisResult);

        String analysisRawJson = toJson(analysisResult);

        var estimatedCost = extractEstimatedCost(proposal);

        var siteAnalysis = new SiteAnalysis(
                UUID.randomUUID(),
                tenantId,
                companyId,
                analysisResult.url(),
                analysisResult.visualScore(),
                analysisResult.performanceScore(),
                analysisResult.seoScore(),
                analysisResult.accessibilityScore(),
                analysisResult.responsivenessScore(),
                analysisResult.sslValid(),
                String.join(", ", analysisResult.technologiesFound()),
                analysisResult.cmsDetected(),
                analysisResult.hostingDetected(),
                analysisResult.suggestionsAsString(),
                estimatedCost,
                analysisRawJson,
                LocalDateTime.now()
        );

        siteAnalysisRepository.save(siteAnalysis);

        log.info("Site analysis completed - id={}, url={}", siteAnalysis.id(), analysisResult.url());

        return new AnalysisResult(siteAnalysis, proposal);
    }

    public List<SiteAnalysis> getAnalysisHistory() {
        var tenantId = getTenantId();
        return siteAnalysisRepository.findByTenantId(tenantId);
    }

    public SiteAnalysis getAnalysisById(UUID id) {
        return siteAnalysisRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("SiteAnalysis", id));
    }

    public record AnalysisResult(SiteAnalysis analysis, String proposal) {}

    private UUID getTenantId() {
        var tid = TenantContext.getTenantId();
        if (tid == null) throw new NotFoundException("Tenant context not found");
        return tid;
    }

    private String toJson(SiteAnalysisResult result) {
        try {
            return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(result);
        } catch (JsonProcessingException e) {
            log.error("Failed to serialize analysis result", e);
            return null;
        }
    }

    private java.math.BigDecimal extractEstimatedCost(String proposal) {
        return java.math.BigDecimal.valueOf(5000);
    }
}
