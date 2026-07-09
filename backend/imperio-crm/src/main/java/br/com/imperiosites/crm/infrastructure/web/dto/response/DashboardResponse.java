package br.com.imperiosites.crm.infrastructure.web.dto.response;

import br.com.imperiosites.crm.shared.enums.AppointmentType;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public final class DashboardResponse {

    private DashboardResponse() {}

    public record FullDashboardResponse(
            @JsonProperty("summary") SummaryCardsResponse summary,
            @JsonProperty("monthly_data") List<MonthlyChartData> monthlyData,
            @JsonProperty("pipeline_summary") PipelineSummaryResponse pipelineSummary,
            @JsonProperty("recent_deals") List<RecentDealResponse> recentDeals,
            @JsonProperty("upcoming_appointments") List<UpcomingAppointmentResponse> upcomingAppointments,
            @JsonProperty("pipeline_breakdown") List<PipelineResponse.StageSummary> pipelineBreakdown
    ) {}

    public record SummaryCardsResponse(
            @JsonProperty("active_companies") long activeCompanies,
            @JsonProperty("total_leads") long totalLeads,
            @JsonProperty("active_deals") long activeDeals,
            @JsonProperty("pipeline_value") BigDecimal pipelineValue,
            @JsonProperty("won_this_month") long wonThisMonth,
            @JsonProperty("won_this_month_value") BigDecimal wonThisMonthValue,
            @JsonProperty("revenue_30_days") BigDecimal revenue30Days,
            @JsonProperty("conversion_rate") BigDecimal conversionRate,
            @JsonProperty("overdue_count") long overdueCount,
            @JsonProperty("overdue_amount") BigDecimal overdueAmount
    ) {}

    public record MonthlyChartData(
            @JsonProperty("month") String month,
            @JsonProperty("income") BigDecimal income,
            @JsonProperty("expense") BigDecimal expense
    ) {}

    public record PipelineSummaryResponse(
            @JsonProperty("stages") List<PipelineResponse.StageSummary> stages
    ) {}

    public record RecentDealResponse(
            @JsonProperty("id") UUID id,
            @JsonProperty("title") String title,
            @JsonProperty("value") BigDecimal value,
            @JsonProperty("stage_name") String stageName,
            @JsonProperty("company_name") String companyName,
            @JsonProperty("created_at") LocalDateTime createdAt
    ) {}

    public record UpcomingAppointmentResponse(
            @JsonProperty("id") UUID id,
            @JsonProperty("title") String title,
            @JsonProperty("start_at") LocalDateTime startAt,
            @JsonProperty("type") AppointmentType type,
            @JsonProperty("person_name") String personName
    ) {}

    public record ContactBreakdownResponse(
            @JsonProperty("active_clients") long activeClients,
            @JsonProperty("leads") long leads,
            @JsonProperty("prospects") long prospects
    ) {}
}
