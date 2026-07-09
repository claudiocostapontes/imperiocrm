package br.com.imperiosites.crm.core.usecase;

import br.com.imperiosites.crm.core.domain.entity.Deal;
import br.com.imperiosites.crm.core.domain.entity.DealActivity;
import br.com.imperiosites.crm.core.domain.entity.PipelineStage;
import br.com.imperiosites.crm.core.domain.repository.DealActivityRepository;
import br.com.imperiosites.crm.core.domain.repository.DealRepository;
import br.com.imperiosites.crm.core.domain.repository.PipelineStageRepository;
import br.com.imperiosites.crm.infrastructure.multitenant.TenantContext;
import br.com.imperiosites.crm.infrastructure.persistence.entity.CompanyEntity;
import br.com.imperiosites.crm.infrastructure.persistence.entity.PersonEntity;
import br.com.imperiosites.crm.infrastructure.persistence.repository.CompanyJpaRepository;
import br.com.imperiosites.crm.infrastructure.persistence.repository.PersonJpaRepository;
import br.com.imperiosites.crm.infrastructure.web.dto.request.PipelineRequest.*;
import br.com.imperiosites.crm.infrastructure.web.dto.response.PipelineResponse;
import br.com.imperiosites.crm.infrastructure.web.dto.response.PipelineResponse.*;
import br.com.imperiosites.crm.shared.exception.DomainException;
import br.com.imperiosites.crm.shared.exception.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Transactional
public class PipelineUseCase {

    private final PipelineStageRepository pipelineStageRepository;
    private final DealRepository dealRepository;
    private final DealActivityRepository dealActivityRepository;
    private final CompanyJpaRepository companyJpaRepository;
    private final PersonJpaRepository personJpaRepository;

    public PipelineUseCase(PipelineStageRepository pipelineStageRepository,
                           DealRepository dealRepository,
                           DealActivityRepository dealActivityRepository,
                           CompanyJpaRepository companyJpaRepository,
                           PersonJpaRepository personJpaRepository) {
        this.pipelineStageRepository = pipelineStageRepository;
        this.dealRepository = dealRepository;
        this.dealActivityRepository = dealActivityRepository;
        this.companyJpaRepository = companyJpaRepository;
        this.personJpaRepository = personJpaRepository;
    }

    @Transactional(readOnly = true)
    public PipelineResponse.FullPipelineResponse getPipeline() {
        var tenantId = getTenantId();
        var stages = pipelineStageRepository.findByTenantIdOrderByStageOrder(tenantId);

        var stageWithDeals = stages.stream().map(stage -> {
            var deals = dealRepository.findByTenantIdAndPipelineStageId(tenantId, stage.id());
            var dealResponses = deals.stream().map(this::toDealResponse).toList();
            var totalValue = deals.stream()
                    .map(Deal::value)
                    .filter(Objects::nonNull)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            return new StageWithDeals(stage, dealResponses, dealResponses.size(), totalValue);
        }).toList();

        return new PipelineResponse.FullPipelineResponse(stageWithDeals);
    }

    @Transactional(readOnly = true)
    public PipelineSummaryResponse getPipelineSummary() {
        var tenantId = getTenantId();
        var stages = pipelineStageRepository.findByTenantIdOrderByStageOrder(tenantId);
        var totalDeals = dealRepository.countByTenantId(tenantId);
        var totalValue = dealRepository.sumByTenantId(tenantId);
        var wonCount = dealRepository.countWonByTenantId(tenantId);
        var wonValue = dealRepository.sumWonValueByTenantId(tenantId);
        var conversionRate = totalDeals > 0
                ? BigDecimal.valueOf(wonCount).multiply(BigDecimal.valueOf(100))
                        .divide(BigDecimal.valueOf(totalDeals), 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        var stageSummaries = stages.stream().map(stage -> {
            var count = dealRepository.countByTenantIdAndPipelineStageId(tenantId, stage.id());
            var stageValue = dealRepository.sumValueByTenantIdAndPipelineStageId(tenantId, stage.id());
            return new StageSummary(stage.id(), stage.name(), count, stageValue, stage.color());
        }).toList();

        return new PipelineSummaryResponse(totalDeals, totalValue, wonCount, wonValue, conversionRate, stageSummaries);
    }

    public void moveDeal(UUID dealId, UUID targetStageId, Integer newPosition) {
        var deal = getDealOrThrow(dealId);
        var targetStage = pipelineStageRepository.findById(targetStageId)
                .orElseThrow(() -> new NotFoundException("PipelineStage", targetStageId));

        if (!deal.pipelineStageId().equals(targetStageId)) {
            var oldStageName = pipelineStageRepository.findById(deal.pipelineStageId())
                    .map(PipelineStage::name).orElse("Unknown");

            var updated = deal.moveToStage(targetStageId);
            dealRepository.save(updated);

            recordActivity(dealId, "STAGE_CHANGED",
                    "Moved from \"" + oldStageName + "\" to \"" + targetStage.name() + "\"",
                    oldStageName, targetStage.name());
        }
    }

    public DealResponse createDeal(CreateDealRequest request) {
        var tenantId = getTenantId();
        pipelineStageRepository.findById(request.pipelineStageId())
                .orElseThrow(() -> new NotFoundException("PipelineStage", request.pipelineStageId()));

        var deal = new Deal(UUID.randomUUID(), tenantId, request.companyId(), request.personId(),
                request.pipelineStageId(), request.title(), request.description(),
                request.value() != null ? request.value() : BigDecimal.ZERO,
                request.currency() != null ? request.currency() : "BRL",
                request.probability() != null ? request.probability() : 0,
                request.expectedCloseDate(), null, null, request.source(),
                LocalDateTime.now(), LocalDateTime.now());

        deal = dealRepository.save(deal);
        recordActivity(deal.id(), "CREATED", "Deal created: " + deal.title(), null, deal.title());

        return toDealResponse(deal);
    }

    public DealResponse updateDeal(UUID id, UpdateDealRequest request) {
        var deal = getDealOrThrow(id);

        var title = request.title() != null ? request.title() : deal.title();
        var description = request.description() != null ? request.description() : deal.description();
        var value = request.value() != null ? request.value() : deal.value();
        var currency = request.currency() != null ? request.currency() : deal.currency();
        var probability = request.probability() != null ? request.probability() : deal.probability();
        var expectedCloseDate = request.expectedCloseDate() != null ? request.expectedCloseDate() : deal.expectedCloseDate();
        var companyId = request.companyId() != null ? request.companyId() : deal.companyId();
        var personId = request.personId() != null ? request.personId() : deal.personId();
        var pipelineStageId = request.pipelineStageId() != null ? request.pipelineStageId() : deal.pipelineStageId();
        var source = request.source() != null ? request.source() : deal.source();

        if (!deal.title().equals(title))
            recordActivity(id, "FIELD_CHANGED", "Title changed", deal.title(), title);
        if (!deal.value().equals(value))
            recordActivity(id, "FIELD_CHANGED", "Value changed",
                    deal.value().toString(), value.toString());
        if (!deal.pipelineStageId().equals(pipelineStageId)) {
            var oldName = pipelineStageRepository.findById(deal.pipelineStageId())
                    .map(PipelineStage::name).orElse("Unknown");
            var newName = pipelineStageRepository.findById(pipelineStageId)
                    .map(PipelineStage::name).orElse("Unknown");
            recordActivity(id, "STAGE_CHANGED",
                    "Stage changed from \"" + oldName + "\" to \"" + newName + "\"",
                    oldName, newName);
        }

        var updated = new Deal(deal.id(), deal.tenantId(), companyId, personId, pipelineStageId,
                title, description, value, currency, probability, expectedCloseDate,
                deal.closedAt(), deal.lostReason(), source, deal.createdAt(), LocalDateTime.now());

        updated = dealRepository.save(updated);
        return toDealResponse(updated);
    }

    public void deleteDeal(UUID id) {
        getDealOrThrow(id);
        dealActivityRepository.deleteByDealId(id);
        dealRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public DealDetailResponse getDealById(UUID id) {
        var deal = getDealOrThrow(id);
        var activities = dealActivityRepository.findByDealIdOrderByCreatedAtDesc(id).stream()
                .map(this::toActivityResponse)
                .toList();
        return new DealDetailResponse(toDealResponse(deal), activities);
    }

    @Transactional(readOnly = true)
    public List<DealActivityResponse> getDealActivities(UUID dealId) {
        return dealActivityRepository.findByDealIdOrderByCreatedAtDesc(dealId).stream()
                .map(this::toActivityResponse)
                .toList();
    }

    public void closeDealWon(UUID id) {
        var deal = getDealOrThrow(id);
        if (deal.closedAt() != null) {
            throw new DomainException("Deal is already closed");
        }
        dealRepository.save(deal.closeWon());
        recordActivity(id, "CLOSED_WON", "Deal closed as won", null, "Won");
    }

    public void closeDealLost(UUID id, String reason) {
        var deal = getDealOrThrow(id);
        if (deal.closedAt() != null) {
            throw new DomainException("Deal is already closed");
        }
        dealRepository.save(deal.closeLost(reason));
        recordActivity(id, "CLOSED_LOST", "Deal closed as lost: " + reason, null, reason);
    }

    @Transactional(readOnly = true)
    public List<PipelineStage> getStages() {
        return pipelineStageRepository.findByTenantIdOrderByStageOrder(getTenantId());
    }

    public PipelineStage createStage(CreateStageRequest request) {
        var tenantId = getTenantId();
        if (pipelineStageRepository.existsByTenantIdAndName(tenantId, request.name())) {
            throw new DomainException("A stage with the name \"" + request.name() + "\" already exists");
        }
        var stages = pipelineStageRepository.findByTenantIdOrderByStageOrder(tenantId);
        var maxOrder = stages.stream().mapToInt(PipelineStage::stageOrder).max().orElse(-1);
        var stage = new PipelineStage(UUID.randomUUID(), tenantId, request.name(), null,
                maxOrder + 1, request.color(), request.probability(),
                LocalDateTime.now(), LocalDateTime.now());
        return pipelineStageRepository.save(stage);
    }

    public PipelineStage updateStage(UUID id, UpdateStageRequest request) {
        var stage = pipelineStageRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("PipelineStage", id));
        var name = request.name() != null ? request.name() : stage.name();
        var description = request.description() != null ? request.description() : stage.description();
        var color = request.color() != null ? request.color() : stage.color();
        var probability = request.probability() != null ? request.probability() : stage.probability();
        var updated = new PipelineStage(stage.id(), stage.tenantId(), name, description,
                stage.stageOrder(), color, probability, stage.createdAt(), LocalDateTime.now());
        return pipelineStageRepository.save(updated);
    }

    public List<PipelineStage> reorderStages(List<UUID> stageIds) {
        var tenantId = getTenantId();
        var existing = pipelineStageRepository.findByTenantIdOrderByStageOrder(tenantId);
        var stageMap = existing.stream().collect(Collectors.toMap(PipelineStage::id, Function.identity()));
        var reordered = new ArrayList<PipelineStage>();
        for (int i = 0; i < stageIds.size(); i++) {
            var stage = stageMap.get(stageIds.get(i));
            if (stage == null) throw new NotFoundException("PipelineStage", stageIds.get(i));
            var updated = new PipelineStage(stage.id(), stage.tenantId(), stage.name(),
                    stage.description(), i, stage.color(), stage.probability(),
                    stage.createdAt(), LocalDateTime.now());
            reordered.add(pipelineStageRepository.save(updated));
        }
        return reordered;
    }

    public void deleteStage(UUID id) {
        var stage = pipelineStageRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("PipelineStage", id));
        var dealCount = dealRepository.countByTenantIdAndPipelineStageId(stage.tenantId(), id);
        if (dealCount > 0) {
            throw new DomainException(
                    "Cannot delete stage \"" + stage.name() + "\" because it contains " + dealCount + " deals");
        }
        pipelineStageRepository.deleteById(id);
    }

    private DealResponse toDealResponse(Deal deal) {
        var companyName = deal.companyId() != null
                ? companyJpaRepository.findById(deal.companyId()).map(CompanyEntity::getTradeName).orElse(null)
                : null;
        var personName = deal.personId() != null
                ? personJpaRepository.findById(deal.personId()).map(PersonEntity::getName).orElse(null)
                : null;
        var stageName = pipelineStageRepository.findById(deal.pipelineStageId())
                .map(PipelineStage::name).orElse(null);
        return new DealResponse(deal.id(), deal.title(), deal.description(), deal.value(),
                deal.currency(), deal.probability(), deal.expectedCloseDate(), deal.closedAt(),
                deal.lostReason(), deal.source(), deal.companyId(), companyName, deal.personId(),
                personName, deal.pipelineStageId(), stageName, deal.createdAt(), deal.updatedAt());
    }

    private DealActivityResponse toActivityResponse(DealActivity activity) {
        return new DealActivityResponse(activity.id(), activity.dealId(), activity.userId(),
                activity.activityType(), activity.description(), activity.oldValue(),
                activity.newValue(), activity.createdAt());
    }

    private void recordActivity(UUID dealId, String type, String description, String oldValue, String newValue) {
        var activity = new DealActivity(UUID.randomUUID(), dealId, null, type, description,
                oldValue, newValue, LocalDateTime.now());
        dealActivityRepository.save(activity);
    }

    private Deal getDealOrThrow(UUID id) {
        return dealRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Deal", id));
    }

    private UUID getTenantId() {
        var tid = TenantContext.getTenantId();
        if (tid == null) throw new NotFoundException("Tenant context not found");
        return UUID.fromString(String.valueOf(tid));
    }
}
