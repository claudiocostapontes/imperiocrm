package br.com.imperiosites.crm.core.usecase;

import br.com.imperiosites.crm.core.domain.entity.SiteAnalysis;
import br.com.imperiosites.crm.core.domain.repository.SiteAnalysisRepository;
import br.com.imperiosites.crm.infrastructure.ai.CommercialIntelligenceService;
import br.com.imperiosites.crm.infrastructure.integration.siteanalyzer.SiteAnalysisResult;
import br.com.imperiosites.crm.infrastructure.integration.siteanalyzer.SiteAnalyzerService;
import br.com.imperiosites.crm.infrastructure.multitenant.TenantContext;
import br.com.imperiosites.crm.shared.exception.NotFoundException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.times;

@ExtendWith(MockitoExtension.class)
class CommercialIntelligenceUseCaseTest {

    @Mock
    private SiteAnalyzerService siteAnalyzerService;

    @Mock
    private CommercialIntelligenceService commercialIntelligenceService;

    @Mock
    private SiteAnalysisRepository siteAnalysisRepository;

    @Mock
    private ObjectMapper objectMapper;

    @InjectMocks
    private CommercialIntelligenceUseCase useCase;

    private static final UUID TENANT_ID = UUID.randomUUID();
    private static final UUID ANALYSIS_ID = UUID.randomUUID();
    private static final UUID COMPANY_ID = UUID.randomUUID();
    private static final String URL = "https://exemplo.com.br";

    private SiteAnalysisResult createResult() {
        return new SiteAnalysisResult(
                URL, "Exemplo", "Descrição", true,
                "H1: 1, H2: 3, H3: 5", true,
                List.of("React", "Node.js"), "WordPress", "Cloudflare",
                true, 250_000L, 15,
                BigDecimal.valueOf(85), BigDecimal.valueOf(70),
                BigDecimal.valueOf(90), BigDecimal.valueOf(60),
                BigDecimal.valueOf(80),
                List.of("Melhorar performance", "Adicionar SSL"),
                java.util.Map.of("key", "value")
        );
    }

    private SiteAnalysis createAnalysis() {
        return new SiteAnalysis(
                ANALYSIS_ID, TENANT_ID, COMPANY_ID, URL,
                BigDecimal.valueOf(85), BigDecimal.valueOf(70),
                BigDecimal.valueOf(90), BigDecimal.valueOf(60),
                BigDecimal.valueOf(80), true,
                "React, Node.js", "WordPress", "Cloudflare",
                "Melhorar performance\nAdicionar SSL",
                BigDecimal.valueOf(5000), "{\"raw\":\"data\"}",
                LocalDateTime.now()
        );
    }

    @Test
    void analyzeSite_shouldReturnAnalysisWithProposal() {
        var analysisResult = createResult();
        var proposal = "Proposta comercial para modernização do site...";

        given(siteAnalyzerService.analyze(URL)).willReturn(analysisResult);
        given(commercialIntelligenceService.generateProposal(analysisResult)).willReturn(proposal);
        given(siteAnalysisRepository.save(any(SiteAnalysis.class))).willAnswer(i -> i.getArgument(0));

        try (var mockedTenant = mockStatic(TenantContext.class)) {
            mockedTenant.when(TenantContext::getTenantId).thenReturn(TENANT_ID.toString());

            var result = useCase.analyzeSite(URL, COMPANY_ID);

            assertThat(result.analysis()).isNotNull();
            assertThat(result.proposal()).isEqualTo(proposal);
            assertThat(result.analysis().url()).isEqualTo(URL);
            assertThat(result.analysis().tenantId()).isEqualTo(TENANT_ID);
            assertThat(result.analysis().visualScore()).isEqualByComparingTo(BigDecimal.valueOf(85));
            assertThat(result.analysis().sslValid()).isTrue();
            assertThat(result.analysis().technologiesFound()).contains("React");

            then(siteAnalyzerService).should(times(1)).analyze(URL);
            then(commercialIntelligenceService).should(times(1)).generateProposal(analysisResult);
            then(siteAnalysisRepository).should(times(1)).save(any(SiteAnalysis.class));
        }
    }

    @Test
    void getAnalysisHistory_shouldReturnList() {
        var analysis = createAnalysis();

        try (var mockedTenant = mockStatic(TenantContext.class)) {
            mockedTenant.when(TenantContext::getTenantId).thenReturn(TENANT_ID.toString());
            given(siteAnalysisRepository.findByTenantId(TENANT_ID)).willReturn(List.of(analysis));

            var result = useCase.getAnalysisHistory();

            assertThat(result).hasSize(1);
            assertThat(result.getFirst().id()).isEqualTo(ANALYSIS_ID);
            assertThat(result.getFirst().url()).isEqualTo(URL);
        }
    }

    @Test
    void getAnalysisById_shouldReturnWhenFound() {
        var analysis = createAnalysis();

        given(siteAnalysisRepository.findById(ANALYSIS_ID)).willReturn(Optional.of(analysis));

        var result = useCase.getAnalysisById(ANALYSIS_ID);

        assertThat(result.id()).isEqualTo(ANALYSIS_ID);
        assertThat(result.url()).isEqualTo(URL);
    }

    @Test
    void getAnalysisById_shouldThrowWhenNotFound() {
        var id = UUID.randomUUID();

        given(siteAnalysisRepository.findById(id)).willReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.getAnalysisById(id))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("SiteAnalysis");
    }
}
