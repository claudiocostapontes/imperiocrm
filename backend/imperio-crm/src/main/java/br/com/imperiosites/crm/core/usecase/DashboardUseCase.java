package br.com.imperiosites.crm.core.usecase;

import br.com.imperiosites.crm.infrastructure.multitenant.TenantContext;
import br.com.imperiosites.crm.infrastructure.persistence.entity.CompanyEntity;
import br.com.imperiosites.crm.infrastructure.persistence.entity.PersonEntity;
import br.com.imperiosites.crm.infrastructure.persistence.repository.*;
import br.com.imperiosites.crm.infrastructure.web.dto.response.DashboardResponse.*;
import br.com.imperiosites.crm.infrastructure.web.dto.response.PipelineResponse;
import br.com.imperiosites.crm.infrastructure.web.dto.response.PipelineResponse.StageSummary;
import br.com.imperiosites.crm.shared.enums.*;
import br.com.imperiosites.crm.shared.exception.NotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class DashboardUseCase {

    private static final DateTimeFormatter MONTH_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM");

    private final CompanyJpaRepository companyJpaRepository;
    private final PersonJpaRepository personJpaRepository;
    private final DealJpaRepository dealJpaRepository;
    private final FinancialTransactionJpaRepository transactionJpaRepository;
    private final AppointmentJpaRepository appointmentJpaRepository;
    private final PipelineStageJpaRepository pipelineStageJpaRepository;

    @Autowired
    public DashboardUseCase(CompanyJpaRepository companyJpaRepository,
                            PersonJpaRepository personJpaRepository,
                            DealJpaRepository dealJpaRepository,
                            FinancialTransactionJpaRepository transactionJpaRepository,
                            AppointmentJpaRepository appointmentJpaRepository,
                            PipelineStageJpaRepository pipelineStageJpaRepository) {
        this.companyJpaRepository = companyJpaRepository;
        this.personJpaRepository = personJpaRepository;
        this.dealJpaRepository = dealJpaRepository;
        this.transactionJpaRepository = transactionJpaRepository;
        this.appointmentJpaRepository = appointmentJpaRepository;
        this.pipelineStageJpaRepository = pipelineStageJpaRepository;
    }

    @Transactional(readOnly = true)
    public FullDashboardResponse getDashboardData() {
        var tenantId = getTenantId();
        var summary = buildSummaryCards(tenantId);
        var monthlyData = buildMonthlyChartData(tenantId);
        var pipelineSummary = buildPipelineSummary(tenantId);
        var recentDeals = buildRecentDeals(tenantId);
        var upcomingAppointments = buildUpcomingAppointments(tenantId);
        var pipelineBreakdown = buildPipelineBreakdown(tenantId);

        return new FullDashboardResponse(summary, monthlyData, pipelineSummary,
                recentDeals, upcomingAppointments, pipelineBreakdown);
    }

    @Transactional(readOnly = true)
    public SummaryCardsResponse getSummary() {
        return buildSummaryCards(getTenantId());
    }

    @Transactional(readOnly = true)
    public List<MonthlyChartData> getChartData() {
        return buildMonthlyChartData(getTenantId());
    }

    @Transactional(readOnly = true)
    public PipelineSummaryResponse getPipelineSummary() {
        return buildPipelineSummary(getTenantId());
    }

    private SummaryCardsResponse buildSummaryCards(UUID tenantId) {
        var now = LocalDate.now();
        var monthStart = now.withDayOfMonth(1);
        var monthEnd = monthStart.withDayOfMonth(monthStart.lengthOfMonth());
        var thirtyDaysAgo = now.minusDays(30);

        long activeCompanies = companyJpaRepository.findByTenantIdAndStatus(tenantId, CompanyStatus.ACTIVE).size();
        long totalLeads = personJpaRepository.findByTenantIdAndStatus(tenantId, PersonStatus.LEAD).size();

        var allDeals = dealJpaRepository.findByTenantIdOrderByCreatedAtDesc(tenantId);

        long activeDeals = allDeals.stream()
                .filter(d -> d.getClosedAt() == null)
                .count();

        BigDecimal pipelineValue = allDeals.stream()
                .filter(d -> d.getClosedAt() == null)
                .map(d -> d.getValue() != null ? d.getValue() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        long wonThisMonth = allDeals.stream()
                .filter(d -> d.getClosedAt() != null && d.getLostReason() == null
                        && !d.getClosedAt().toLocalDate().isBefore(monthStart)
                        && !d.getClosedAt().toLocalDate().isAfter(monthEnd))
                .count();

        BigDecimal wonThisMonthValue = allDeals.stream()
                .filter(d -> d.getClosedAt() != null && d.getLostReason() == null
                        && !d.getClosedAt().toLocalDate().isBefore(monthStart)
                        && !d.getClosedAt().toLocalDate().isAfter(monthEnd))
                .map(d -> d.getValue() != null ? d.getValue() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal revenue30Days = transactionJpaRepository.sumByTenantIdAndTypeAndStatusAndDueDateBetween(
                tenantId, TransactionType.INCOME, TransactionStatus.PAID, thirtyDaysAgo, now);

        long wonCount = allDeals.stream()
                .filter(d -> d.getClosedAt() != null && d.getLostReason() == null)
                .count();
        long lostCount = allDeals.stream()
                .filter(d -> d.getClosedAt() != null && d.getLostReason() != null)
                .count();
        BigDecimal conversionRate = (wonCount + lostCount) > 0
                ? BigDecimal.valueOf(wonCount).multiply(BigDecimal.valueOf(100))
                        .divide(BigDecimal.valueOf(wonCount + lostCount), 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        var overdue = transactionJpaRepository.findOverdue(tenantId, now);
        long overdueCount = overdue.size();
        BigDecimal overdueAmount = overdue.stream()
                .map(t -> t.getAmount() != null ? t.getAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new SummaryCardsResponse(activeCompanies, totalLeads, activeDeals, pipelineValue,
                wonThisMonth, wonThisMonthValue, revenue30Days, conversionRate,
                overdueCount, overdueAmount);
    }

    private List<MonthlyChartData> buildMonthlyChartData(UUID tenantId) {
        var now = LocalDate.now();
        var data = new java.util.ArrayList<MonthlyChartData>();
        for (int i = 11; i >= 0; i--) {
            var monthStart = now.minusMonths(i).withDayOfMonth(1);
            var monthEnd = monthStart.withDayOfMonth(monthStart.lengthOfMonth());
            var income = transactionJpaRepository.sumByTenantIdAndTypeAndStatusAndDueDateBetween(
                    tenantId, TransactionType.INCOME, TransactionStatus.PAID, monthStart, monthEnd);
            var expense = transactionJpaRepository.sumByTenantIdAndTypeAndStatusAndDueDateBetween(
                    tenantId, TransactionType.EXPENSE, TransactionStatus.PAID, monthStart, monthEnd);
            data.add(new MonthlyChartData(monthStart.format(MONTH_FORMAT), income, expense));
        }
        return data;
    }

    private PipelineSummaryResponse buildPipelineSummary(UUID tenantId) {
        var stages = pipelineStageJpaRepository.findByTenantIdOrderByStageOrder(tenantId);
        var stageSummaries = stages.stream().map(stage -> {
            var count = dealJpaRepository.countByTenantIdAndPipelineStageId(tenantId, stage.getId());
            var stageValue = dealJpaRepository.sumValueByTenantIdAndPipelineStageId(tenantId, stage.getId());
            return new StageSummary(stage.getId(), stage.getName(), count, stageValue, stage.getColor());
        }).toList();
        return new PipelineSummaryResponse(stageSummaries);
    }

    private List<PipelineResponse.StageSummary> buildPipelineBreakdown(UUID tenantId) {
        return buildPipelineSummary(tenantId).stages();
    }

    private List<RecentDealResponse> buildRecentDeals(UUID tenantId) {
        var allDeals = dealJpaRepository.findByTenantIdOrderByCreatedAtDesc(tenantId);
        return allDeals.stream().limit(10).map(deal -> {
            var stageName = pipelineStageJpaRepository.findById(deal.getPipelineStageId())
                    .map(s -> s.getName()).orElse(null);
            var companyName = deal.getCompanyId() != null
                    ? companyJpaRepository.findById(deal.getCompanyId()).map(CompanyEntity::getTradeName).orElse(null)
                    : null;
            return new RecentDealResponse(deal.getId(), deal.getTitle(), deal.getValue(),
                    stageName, companyName, deal.getCreatedAt());
        }).toList();
    }

    private List<UpcomingAppointmentResponse> buildUpcomingAppointments(UUID tenantId) {
        var now = LocalDateTime.now();
        var end = now.plusDays(7);
        var appointments = appointmentJpaRepository.findByTenantIdAndStartAtBetweenOrderByStartAtAsc(tenantId, now, end);
        return appointments.stream().map(appt -> {
            var personName = appt.getPersonId() != null
                    ? personJpaRepository.findById(appt.getPersonId()).map(PersonEntity::getName).orElse(null)
                    : null;
            return new UpcomingAppointmentResponse(appt.getId(), appt.getTitle(),
                    appt.getStartAt(), appt.getType(), personName);
        }).toList();
    }

    private UUID getTenantId() {
        var tid = TenantContext.getTenantId();
        if (tid == null) throw new NotFoundException("Tenant context not found");
        return UUID.fromString(String.valueOf(tid));
    }
}
