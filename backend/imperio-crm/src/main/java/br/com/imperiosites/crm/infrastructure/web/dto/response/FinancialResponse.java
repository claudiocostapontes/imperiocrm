package br.com.imperiosites.crm.infrastructure.web.dto.response;

import br.com.imperiosites.crm.shared.enums.FinancialAccountType;
import br.com.imperiosites.crm.shared.enums.SubscriptionStatus;
import br.com.imperiosites.crm.shared.enums.TransactionStatus;
import br.com.imperiosites.crm.shared.enums.TransactionType;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public final class FinancialResponse {

    private FinancialResponse() {}

    public record AccountResponse(
            UUID id,
            @JsonProperty("tenant_id") UUID tenantId,
            String name,
            FinancialAccountType type,
            String description,
            @JsonProperty("created_at") LocalDateTime createdAt,
            @JsonProperty("updated_at") LocalDateTime updatedAt
    ) {}

    public record TransactionResponse(
            UUID id,
            @JsonProperty("tenant_id") UUID tenantId,
            @JsonProperty("account_id") UUID accountId,
            @JsonProperty("deal_id") UUID dealId,
            String description,
            BigDecimal amount,
            TransactionType type,
            TransactionStatus status,
            @JsonProperty("due_date") LocalDate dueDate,
            @JsonProperty("paid_at") LocalDateTime paidAt,
            @JsonProperty("payment_method") String paymentMethod,
            @JsonProperty("payment_proof_url") String paymentProofUrl,
            boolean recurring,
            @JsonProperty("recurring_interval") String recurringInterval,
            @JsonProperty("created_at") LocalDateTime createdAt,
            @JsonProperty("updated_at") LocalDateTime updatedAt
    ) {}

    public record SubscriptionResponse(
            UUID id,
            @JsonProperty("tenant_id") UUID tenantId,
            @JsonProperty("company_id") UUID companyId,
            String plan,
            SubscriptionStatus status,
            BigDecimal amount,
            @JsonProperty("billing_cycle") String billingCycle,
            @JsonProperty("next_billing_at") LocalDateTime nextBillingAt,
            @JsonProperty("trial_ends_at") LocalDateTime trialEndsAt,
            @JsonProperty("created_at") LocalDateTime createdAt,
            @JsonProperty("updated_at") LocalDateTime updatedAt
    ) {}

    public record MonthlyChartData(
            @JsonProperty("month") String month,
            @JsonProperty("income") BigDecimal income,
            @JsonProperty("expense") BigDecimal expense
    ) {}

    public record FinancialDashboardResponse(
            @JsonProperty("total_receivables") BigDecimal totalReceivables,
            @JsonProperty("total_payables") BigDecimal totalPayables,
            BigDecimal balance,
            @JsonProperty("overdue_amount") BigDecimal overdueAmount,
            @JsonProperty("overdue_count") long overdueCount,
            @JsonProperty("monthly_data") List<MonthlyChartData> monthlyData,
            @JsonProperty("recent_transactions") List<TransactionResponse> recentTransactions
    ) {}

    public record DashboardSummaryResponse(
            @JsonProperty("total_receivables") BigDecimal totalReceivables,
            @JsonProperty("total_payables") BigDecimal totalPayables,
            BigDecimal balance,
            @JsonProperty("overdue_amount") BigDecimal overdueAmount
    ) {}

    public record CashFlowProjectionItem(
            @JsonProperty("date") LocalDate date,
            @JsonProperty("projected_income") BigDecimal projectedIncome,
            @JsonProperty("projected_expense") BigDecimal projectedExpense,
            @JsonProperty("projected_balance") BigDecimal projectedBalance
    ) {}

    public record CashFlowProjectionResponse(
            @JsonProperty("start_date") LocalDate startDate,
            @JsonProperty("end_date") LocalDate endDate,
            @JsonProperty("projected_income") BigDecimal projectedIncome,
            @JsonProperty("projected_expense") BigDecimal projectedExpense,
            @JsonProperty("projected_balance") BigDecimal projectedBalance,
            @JsonProperty("items") List<CashFlowProjectionItem> items
    ) {}
}
