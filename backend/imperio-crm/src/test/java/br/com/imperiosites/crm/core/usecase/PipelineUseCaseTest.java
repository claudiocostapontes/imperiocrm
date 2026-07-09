package br.com.imperiosites.crm.core.usecase;

import br.com.imperiosites.crm.core.domain.entity.Deal;
import br.com.imperiosites.crm.core.domain.entity.DealActivity;
import br.com.imperiosites.crm.core.domain.entity.PipelineStage;
import br.com.imperiosites.crm.core.domain.repository.DealActivityRepository;
import br.com.imperiosites.crm.core.domain.repository.DealRepository;
import br.com.imperiosites.crm.core.domain.repository.PipelineStageRepository;
import br.com.imperiosites.crm.infrastructure.multitenant.TenantContext;
import br.com.imperiosites.crm.infrastructure.persistence.entity.CompanyEntity;
import br.com.imperiosites.crm.infrastructure.persistence.repository.CompanyJpaRepository;
import br.com.imperiosites.crm.infrastructure.persistence.repository.PersonJpaRepository;
import br.com.imperiosites.crm.infrastructure.web.dto.request.PipelineRequest.CreateDealRequest;
import br.com.imperiosites.crm.infrastructure.web.dto.response.PipelineResponse.FullPipelineResponse;
import br.com.imperiosites.crm.shared.exception.DomainException;
import br.com.imperiosites.crm.shared.exception.NotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;

@ExtendWith(MockitoExtension.class)
class PipelineUseCaseTest {

    @Mock
    private PipelineStageRepository pipelineStageRepository;

    @Mock
    private DealRepository dealRepository;

    @Mock
    private DealActivityRepository dealActivityRepository;

    @Mock
    private CompanyJpaRepository companyJpaRepository;

    @Mock
    private PersonJpaRepository personJpaRepository;

    @InjectMocks
    private PipelineUseCase pipelineUseCase;

    @Captor
    private ArgumentCaptor<Deal> dealCaptor;

    @Captor
    private ArgumentCaptor<DealActivity> activityCaptor;

    private static final UUID TENANT_ID = UUID.randomUUID();
    private static final UUID STAGE_ID = UUID.randomUUID();
    private static final UUID DEAL_ID = UUID.randomUUID();
    private static final UUID COMPANY_ID = UUID.randomUUID();

    private PipelineStage createStage(String name, int order) {
        return new PipelineStage(STAGE_ID, TENANT_ID, name, "Description",
                order, "#6B7280", BigDecimal.valueOf(50),
                LocalDateTime.now(), LocalDateTime.now());
    }

    private Deal createDeal(UUID stageId) {
        return new Deal(DEAL_ID, TENANT_ID, COMPANY_ID, null, stageId,
                "Test Deal", "Description", BigDecimal.valueOf(10000),
                "BRL", 50, LocalDate.now().plusMonths(1),
                null, null, "WEBSITE",
                LocalDateTime.now(), LocalDateTime.now());
    }

    @Test
    void getPipeline_shouldReturnStagesWithDeals() {
        var stage = createStage("Negociação", 2);
        var deal = createDeal(stage.id());
        var company = new CompanyEntity();
        company.setTradeName("Empresa Exemplo");

        given(pipelineStageRepository.findByTenantIdOrderByStageOrder(TENANT_ID))
                .willReturn(List.of(stage));
        given(dealRepository.findByTenantIdAndPipelineStageId(TENANT_ID, stage.id()))
                .willReturn(List.of(deal));
        given(companyJpaRepository.findById(COMPANY_ID)).willReturn(Optional.of(company));
        given(pipelineStageRepository.findById(stage.id())).willReturn(Optional.of(stage));

        try (var mockedTenant = mockStatic(TenantContext.class)) {
            mockedTenant.when(TenantContext::getTenantId).thenReturn(TENANT_ID.toString());

            FullPipelineResponse result = pipelineUseCase.getPipeline();

            assertThat(result.stages()).hasSize(1);
            var stageWithDeals = result.stages().getFirst();
            assertThat(stageWithDeals.stage().name()).isEqualTo("Negociação");
            assertThat(stageWithDeals.deals()).hasSize(1);
            assertThat(stageWithDeals.dealCount()).isEqualTo(1);
            assertThat(stageWithDeals.totalValue()).isEqualByComparingTo(BigDecimal.valueOf(10000));
            assertThat(stageWithDeals.deals().getFirst().title()).isEqualTo("Test Deal");
        }
    }

    @Test
    void createDeal_shouldSaveAndReturnDeal() {
        var request = new CreateDealRequest("New Deal", "Desc", BigDecimal.valueOf(5000),
                "USD", 80, LocalDate.now().plusMonths(2),
                COMPANY_ID, null, STAGE_ID, "INDICATION");
        var stage = createStage("Proposta", 1);

        given(pipelineStageRepository.findById(STAGE_ID)).willReturn(Optional.of(stage));
        given(dealRepository.save(any(Deal.class))).willAnswer(i -> i.getArgument(0));
        given(companyJpaRepository.findById(COMPANY_ID)).willReturn(Optional.empty());
        given(pipelineStageRepository.findById(STAGE_ID)).willReturn(Optional.of(stage));

        try (var mockedTenant = mockStatic(TenantContext.class)) {
            mockedTenant.when(TenantContext::getTenantId).thenReturn(TENANT_ID.toString());

            var result = pipelineUseCase.createDeal(request);

            assertThat(result.title()).isEqualTo("New Deal");
            assertThat(result.value()).isEqualByComparingTo(BigDecimal.valueOf(5000));
            assertThat(result.currency()).isEqualTo("USD");

            then(dealRepository).should(times(1)).save(dealCaptor.capture());
            var savedDeal = dealCaptor.getValue();
            assertThat(savedDeal.title()).isEqualTo("New Deal");
            assertThat(savedDeal.pipelineStageId()).isEqualTo(STAGE_ID);

            then(dealActivityRepository).should(times(1)).save(activityCaptor.capture());
            assertThat(activityCaptor.getValue().activityType()).isEqualTo("CREATED");
        }
    }

    @Test
    void moveDeal_shouldChangeStageAndRecordActivity() {
        var targetStageId = UUID.randomUUID();
        var oldStage = createStage("Lead", 0);
        var deal = new Deal(DEAL_ID, TENANT_ID, COMPANY_ID, null, STAGE_ID,
                "Test Deal", "Desc", BigDecimal.valueOf(10000),
                "BRL", 30, null, null, null, "WEBSITE",
                LocalDateTime.now(), LocalDateTime.now());
        var targetStage = new PipelineStage(targetStageId, TENANT_ID, "Negociação", null,
                1, "#3B82F6", BigDecimal.valueOf(50),
                LocalDateTime.now(), LocalDateTime.now());

        given(dealRepository.findById(DEAL_ID)).willReturn(Optional.of(deal));
        given(pipelineStageRepository.findById(targetStageId)).willReturn(Optional.of(targetStage));
        given(pipelineStageRepository.findById(STAGE_ID)).willReturn(Optional.of(oldStage));
        given(dealRepository.save(any(Deal.class))).willAnswer(i -> i.getArgument(0));

        pipelineUseCase.moveDeal(DEAL_ID, targetStageId, 0);

        then(dealRepository).should(times(1)).save(dealCaptor.capture());
        var savedDeal = dealCaptor.getValue();
        assertThat(savedDeal.pipelineStageId()).isEqualTo(targetStageId);

        then(dealActivityRepository).should(times(1)).save(activityCaptor.capture());
        var activity = activityCaptor.getValue();
        assertThat(activity.activityType()).isEqualTo("STAGE_CHANGED");
        assertThat(activity.description()).contains("Lead").contains("Negociação");
    }

    @Test
    void closeDealWon_shouldUpdateStatus() {
        var deal = createDeal(STAGE_ID);

        given(dealRepository.findById(DEAL_ID)).willReturn(Optional.of(deal));
        given(dealRepository.save(any(Deal.class))).willAnswer(i -> i.getArgument(0));

        pipelineUseCase.closeDealWon(DEAL_ID);

        then(dealRepository).should(times(1)).save(dealCaptor.capture());
        var savedDeal = dealCaptor.getValue();
        assertThat(savedDeal.closedAt()).isNotNull();
        assertThat(savedDeal.lostReason()).isNull();
        assertThat(savedDeal.probability()).isEqualTo(100);

        then(dealActivityRepository).should(times(1)).save(activityCaptor.capture());
        assertThat(activityCaptor.getValue().activityType()).isEqualTo("CLOSED_WON");
    }

    @Test
    void closeDealWon_shouldThrowWhenAlreadyClosed() {
        var deal = new Deal(DEAL_ID, TENANT_ID, COMPANY_ID, null, STAGE_ID,
                "Test Deal", "Desc", BigDecimal.valueOf(10000),
                "BRL", 100, null, LocalDateTime.now(), null, "WEBSITE",
                LocalDateTime.now(), LocalDateTime.now());

        given(dealRepository.findById(DEAL_ID)).willReturn(Optional.of(deal));

        assertThatThrownBy(() -> pipelineUseCase.closeDealWon(DEAL_ID))
                .isInstanceOf(DomainException.class)
                .hasMessageContaining("already closed");
    }

    @Test
    void closeDealLost_shouldUpdateStatusAndSetReason() {
        var deal = createDeal(STAGE_ID);
        var reason = "Budget too high";

        given(dealRepository.findById(DEAL_ID)).willReturn(Optional.of(deal));
        given(dealRepository.save(any(Deal.class))).willAnswer(i -> i.getArgument(0));

        pipelineUseCase.closeDealLost(DEAL_ID, reason);

        then(dealRepository).should(times(1)).save(dealCaptor.capture());
        var savedDeal = dealCaptor.getValue();
        assertThat(savedDeal.closedAt()).isNotNull();
        assertThat(savedDeal.lostReason()).isEqualTo(reason);
        assertThat(savedDeal.probability()).isEqualTo(0);

        then(dealActivityRepository).should(times(1)).save(activityCaptor.capture());
        assertThat(activityCaptor.getValue().activityType()).isEqualTo("CLOSED_LOST");
    }

    @Test
    void deleteDeal_shouldRemoveDeal() {
        var deal = createDeal(STAGE_ID);

        given(dealRepository.findById(DEAL_ID)).willReturn(Optional.of(deal));

        pipelineUseCase.deleteDeal(DEAL_ID);

        then(dealActivityRepository).should(times(1)).deleteByDealId(DEAL_ID);
        then(dealRepository).should(times(1)).deleteById(DEAL_ID);
    }

    @Test
    void deleteDeal_shouldThrowWhenNotFound() {
        given(dealRepository.findById(DEAL_ID)).willReturn(Optional.empty());

        assertThatThrownBy(() -> pipelineUseCase.deleteDeal(DEAL_ID))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("Deal");

        then(dealActivityRepository).should(never()).deleteByDealId(any());
        then(dealRepository).should(never()).deleteById(any());
    }
}
