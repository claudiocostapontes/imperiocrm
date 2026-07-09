package br.com.imperiosites.crm.infrastructure.web.dto.response;

import br.com.imperiosites.crm.core.domain.entity.PipelineStage;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public final class PipelineResponse {

    private PipelineResponse() {}

    public record FullPipelineResponse(
            @JsonProperty("stages") List<StageWithDeals> stages
    ) {}

    public record StageWithDeals(
            @JsonProperty("stage") PipelineStage stage,
            @JsonProperty("deals") List<DealResponse> deals,
            @JsonProperty("deal_count") int dealCount,
            @JsonProperty("total_value") BigDecimal totalValue
    ) {}

    public record DealResponse(
            @JsonProperty("id") UUID id,
            @JsonProperty("title") String title,
            @JsonProperty("description") String description,
            @JsonProperty("value") BigDecimal value,
            @JsonProperty("currency") String currency,
            @JsonProperty("probability") Integer probability,
            @JsonProperty("expected_close_date") LocalDate expectedCloseDate,
            @JsonProperty("closed_at") LocalDateTime closedAt,
            @JsonProperty("lost_reason") String lostReason,
            @JsonProperty("source") String source,
            @JsonProperty("company_id") UUID companyId,
            @JsonProperty("company_name") String companyName,
            @JsonProperty("person_id") UUID personId,
            @JsonProperty("person_name") String personName,
            @JsonProperty("pipeline_stage_id") UUID pipelineStageId,
            @JsonProperty("stage_name") String stageName,
            @JsonProperty("created_at") LocalDateTime createdAt,
            @JsonProperty("updated_at") LocalDateTime updatedAt
    ) {}

    public record PipelineSummaryResponse(
            @JsonProperty("total_deals") long totalDeals,
            @JsonProperty("total_value") BigDecimal totalValue,
            @JsonProperty("won_count") long wonCount,
            @JsonProperty("won_value") BigDecimal wonValue,
            @JsonProperty("conversion_rate") BigDecimal conversionRate,
            @JsonProperty("stage_summaries") List<StageSummary> stageSummaries
    ) {}

    public record StageSummary(
            @JsonProperty("stage_id") UUID stageId,
            @JsonProperty("stage_name") String stageName,
            @JsonProperty("deal_count") long dealCount,
            @JsonProperty("total_value") BigDecimal totalValue,
            @JsonProperty("color") String color
    ) {}

    public record DealDetailResponse(
            @JsonProperty("deal") DealResponse deal,
            @JsonProperty("activities") List<DealActivityResponse> activities
    ) {}

    public record DealActivityResponse(
            @JsonProperty("id") UUID id,
            @JsonProperty("deal_id") UUID dealId,
            @JsonProperty("user_id") UUID userId,
            @JsonProperty("activity_type") String activityType,
            @JsonProperty("description") String description,
            @JsonProperty("old_value") String oldValue,
            @JsonProperty("new_value") String newValue,
            @JsonProperty("created_at") LocalDateTime createdAt
    ) {}
}
