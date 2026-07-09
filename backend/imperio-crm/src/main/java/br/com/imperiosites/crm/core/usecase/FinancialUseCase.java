package br.com.imperiosites.crm.core.usecase;

import br.com.imperiosites.crm.core.domain.entity.FinancialAccount;
import br.com.imperiosites.crm.core.domain.entity.FinancialTransaction;
import br.com.imperiosites.crm.core.domain.entity.Subscription;
import br.com.imperiosites.crm.core.domain.repository.FinancialAccountRepository;
import br.com.imperiosites.crm.core.domain.repository.FinancialTransactionRepository;
import br.com.imperiosites.crm.core.domain.repository.SubscriptionRepository;
import br.com.imperiosites.crm.infrastructure.multitenant.TenantContext;
import br.com.imperiosites.crm.infrastructure.web.dto.request.FinancialRequest.CreateAccountRequest;
import br.com.imperiosites.crm.infrastructure.web.dto.request.FinancialRequest.CreateTransactionRequest;
import br.com.imperiosites.crm.infrastructure.web.dto.request.FinancialRequest.UpdateAccountRequest;
import br.com.imperiosites.crm.infrastructure.web.dto.response.FinancialResponse.AccountResponse;
import br.com.imperiosites.crm.infrastructure.web.dto.response.FinancialResponse.CashFlowProjectionItem;
import br.com.imperiosites.crm.infrastructure.web.dto.response.FinancialResponse.CashFlowProjectionResponse;
import br.com.imperiosites.crm.infrastructure.web.dto.response.FinancialResponse.FinancialDashboardResponse;
import br.com.imperiosites.crm.infrastructure.web.dto.response.FinancialResponse.MonthlyChartData;
import br.com.imperiosites.crm.infrastructure.web.dto.response.FinancialResponse.SubscriptionResponse;
import br.com.imperiosites.crm.infrastructure.web.dto.response.FinancialResponse.TransactionResponse;
import br.com.imperiosites.crm.shared.enums.TransactionStatus;
import br.com.imperiosites.crm.shared.enums.TransactionType;
import br.com.imperiosites.crm.shared.exception.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

@Service
@Transactional
public class FinancialUseCase {

    private static final DateTimeFormatter MONTH_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM");

    private final FinancialAccountRepository accountRepository;
    private final FinancialTransactionRepository transactionRepository;
    private final SubscriptionRepository subscriptionRepository;

    public FinancialUseCase(FinancialAccountRepository accountRepository,
                            FinancialTransactionRepository transactionRepository,
                            SubscriptionRepository subscriptionRepository) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
        this.subscriptionRepository = subscriptionRepository;
    }

    // --- Accounts ---

    @Transactional(readOnly = true)
    public List<AccountResponse> listAccounts() {
        var tenantId = getTenantId();
        return accountRepository.findByTenantId(tenantId).stream()
                .map(this::toAccountResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public AccountResponse getAccount(UUID id) {
        var domain = accountRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("FinancialAccount", id));
        return toAccountResponse(domain);
    }

    public AccountResponse createAccount(CreateAccountRequest request) {
        var tenantId = getTenantId();
        var account = new FinancialAccount(
                UUID.randomUUID(), tenantId, request.name(), request.type(),
                request.description(), LocalDateTime.now(), LocalDateTime.now()
        );
        return toAccountResponse(accountRepository.save(account));
    }

    public AccountResponse updateAccount(UUID id, UpdateAccountRequest request) {
        var existing = accountRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("FinancialAccount", id));
        var updated = new FinancialAccount(
                existing.id(), existing.tenantId(),
                request.name() != null ? request.name() : existing.name(),
                existing.type(),
                request.description() != null ? request.description() : existing.description(),
                existing.createdAt(), LocalDateTime.now()
        );
        return toAccountResponse(accountRepository.save(updated));
    }

    public void deleteAccount(UUID id) {
        var entity = accountRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("FinancialAccount", id));
        accountRepository.deleteById(entity.id());
    }

    // --- Transactions ---

    @Transactional(readOnly = true)
    public List<TransactionResponse> listTransactions(String status, String type, LocalDate startDate, LocalDate endDate) {
        var tenantId = getTenantId();
        Stream<FinancialTransaction> stream;

        if (status != null && type != null) {
            var tType = TransactionType.valueOf(type);
            var tStatus = TransactionStatus.valueOf(status);
            stream = transactionRepository.findByTenantIdAndType(tenantId, tType).stream()
                    .filter(t -> t.status() == tStatus);
        } else if (status != null) {
            stream = transactionRepository.findByTenantIdAndStatus(tenantId, TransactionStatus.valueOf(status)).stream();
        } else if (type != null) {
            stream = transactionRepository.findByTenantIdAndType(tenantId, TransactionType.valueOf(type)).stream();
        } else {
            stream = transactionRepository.findByTenantId(tenantId).stream();
        }

        if (startDate != null) {
            stream = stream.filter(t -> t.dueDate() != null && !t.dueDate().isBefore(startDate));
        }
        if (endDate != null) {
            stream = stream.filter(t -> t.dueDate() != null && !t.dueDate().isAfter(endDate));
        }

        return stream.map(this::toTransactionResponse).toList();
    }

    @Transactional(readOnly = true)
    public TransactionResponse getTransaction(UUID id) {
        var domain = transactionRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("FinancialTransaction", id));
        return toTransactionResponse(domain);
    }

    public TransactionResponse createTransaction(CreateTransactionRequest request) {
        var tenantId = getTenantId();
        var account = accountRepository.findById(request.accountId())
                .orElseThrow(() -> new NotFoundException("FinancialAccount", request.accountId()));

        var transaction = new FinancialTransaction(
                UUID.randomUUID(), tenantId, account.id(), request.dealId(),
                request.description(), request.amount(), request.type(),
                TransactionStatus.PENDING, request.dueDate(), null,
                request.paymentMethod(), null, request.recurring(),
                request.recurringInterval(), LocalDateTime.now(), LocalDateTime.now()
        );
        return toTransactionResponse(transactionRepository.save(transaction));
    }

    public TransactionResponse payTransaction(UUID id, LocalDate paidAt, String paymentMethod) {
        var existing = transactionRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("FinancialTransaction", id));
        var paid = existing.markPaid(
                paidAt != null ? paidAt.atStartOfDay() : LocalDateTime.now(),
                paymentMethod
        );
        return toTransactionResponse(transactionRepository.save(paid));
    }

    public TransactionResponse cancelTransaction(UUID id) {
        var existing = transactionRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("FinancialTransaction", id));
        return toTransactionResponse(transactionRepository.save(existing.cancel()));
    }

    public void deleteTransaction(UUID id) {
        var entity = transactionRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("FinancialTransaction", id));
        transactionRepository.deleteById(entity.id());
    }

    // --- Dashboard ---

    @Transactional(readOnly = true)
    public FinancialDashboardResponse getDashboard() {
        var tenantId = getTenantId();
        var now = LocalDate.now();

        var totalReceivables = transactionRepository.sumByTenantIdAndType(tenantId, TransactionType.INCOME);
        var totalPayables = transactionRepository.sumByTenantIdAndType(tenantId, TransactionType.EXPENSE);
        var paidIncome = transactionRepository.sumByTenantIdAndTypeAndStatus(tenantId, TransactionType.INCOME, TransactionStatus.PAID);
        var paidExpense = transactionRepository.sumByTenantIdAndTypeAndStatus(tenantId, TransactionType.EXPENSE, TransactionStatus.PAID);
        var balance = paidIncome.subtract(paidExpense);

        var overdueAmount = transactionRepository.sumByTenantIdAndTypeAndStatus(tenantId, TransactionType.INCOME, TransactionStatus.PENDING);
        var overdueCount = transactionRepository.findOverdue(tenantId, now).size();

        var monthlyData = buildMonthlyChartData(tenantId);
        var recentTransactions = transactionRepository.findByTenantId(tenantId).stream()
                .sorted((a, b) -> b.createdAt().compareTo(a.createdAt()))
                .limit(10)
                .map(this::toTransactionResponse)
                .toList();

        return new FinancialDashboardResponse(
                totalReceivables, totalPayables, balance, overdueAmount,
                overdueCount, monthlyData, recentTransactions
        );
    }

    // --- Cash Flow ---

    @Transactional(readOnly = true)
    public CashFlowProjectionResponse getCashFlow(LocalDate startDate, LocalDate endDate) {
        var tenantId = getTenantId();

        if (startDate == null) startDate = LocalDate.now();
        if (endDate == null) endDate = startDate.plusMonths(3);

        var transactions = transactionRepository.findByTenantIdAndDueDateBetween(tenantId, startDate, endDate);

        var items = new ArrayList<CashFlowProjectionItem>();
        var date = startDate;
        BigDecimal runningBalance = BigDecimal.ZERO;

        while (!date.isAfter(endDate)) {
            var currentDate = date;
            var dayIncome = transactions.stream()
                    .filter(t -> t.type() == TransactionType.INCOME && t.dueDate() != null && t.dueDate().equals(currentDate))
                    .map(FinancialTransaction::amount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            var dayExpense = transactions.stream()
                    .filter(t -> t.type() == TransactionType.EXPENSE && t.dueDate() != null && t.dueDate().equals(currentDate))
                    .map(FinancialTransaction::amount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            runningBalance = runningBalance.add(dayIncome).subtract(dayExpense);
            items.add(new CashFlowProjectionItem(date, dayIncome, dayExpense, runningBalance));
            date = date.plusDays(1);
        }

        var projectedIncome = items.stream().map(CashFlowProjectionItem::projectedIncome).reduce(BigDecimal.ZERO, BigDecimal::add);
        var projectedExpense = items.stream().map(CashFlowProjectionItem::projectedExpense).reduce(BigDecimal.ZERO, BigDecimal::add);
        var projectedBalance = projectedIncome.subtract(projectedExpense);

        return new CashFlowProjectionResponse(startDate, endDate, projectedIncome, projectedExpense, projectedBalance, items);
    }

    // --- Subscriptions ---

    @Transactional(readOnly = true)
    public List<SubscriptionResponse> listSubscriptions() {
        var tenantId = getTenantId();
        return subscriptionRepository.findByTenantId(tenantId).stream()
                .map(this::toSubscriptionResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public SubscriptionResponse getSubscription(UUID id) {
        var domain = subscriptionRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Subscription", id));
        return toSubscriptionResponse(domain);
    }

    // --- Boleto simulation ---

    public String generateBoleto(UUID transactionId) {
        var transaction = transactionRepository.findById(transactionId)
                .orElseThrow(() -> new NotFoundException("FinancialTransaction", transactionId));
        return "34191.75599 12345.678901 23456.789012 1 987650000" + transaction.id().toString().replace("-", "").substring(0, 10);
    }

    // --- Helpers ---

    private List<MonthlyChartData> buildMonthlyChartData(UUID tenantId) {
        var now = LocalDate.now();
        var data = new ArrayList<MonthlyChartData>();
        for (int i = 5; i >= 0; i--) {
            var monthStart = now.minusMonths(i).withDayOfMonth(1);
            var monthEnd = monthStart.withDayOfMonth(monthStart.lengthOfMonth());
            var income = transactionRepository.sumByTenantIdAndTypeAndStatusAndDueDateBetween(
                    tenantId, TransactionType.INCOME, TransactionStatus.PAID, monthStart, monthEnd);
            var expense = transactionRepository.sumByTenantIdAndTypeAndStatusAndDueDateBetween(
                    tenantId, TransactionType.EXPENSE, TransactionStatus.PAID, monthStart, monthEnd);
            data.add(new MonthlyChartData(monthStart.format(MONTH_FORMAT), income, expense));
        }
        return data;
    }

    private AccountResponse toAccountResponse(FinancialAccount a) {
        return new AccountResponse(a.id(), a.tenantId(), a.name(), a.type(), a.description(), a.createdAt(), a.updatedAt());
    }

    private TransactionResponse toTransactionResponse(FinancialTransaction t) {
        return new TransactionResponse(t.id(), t.tenantId(), t.accountId(), t.dealId(), t.description(),
                t.amount(), t.type(), t.status(), t.dueDate(), t.paidAt(), t.paymentMethod(),
                t.paymentProofUrl(), t.recurring(), t.recurringInterval(), t.createdAt(), t.updatedAt());
    }

    private SubscriptionResponse toSubscriptionResponse(Subscription s) {
        return new SubscriptionResponse(s.id(), s.tenantId(), s.companyId(), s.plan(), s.status(),
                s.amount(), s.billingCycle(), s.nextBillingAt(), s.trialEndsAt(), s.createdAt(), s.updatedAt());
    }

    private UUID getTenantId() {
        var tid = TenantContext.getTenantId();
        if (tid == null) throw new NotFoundException("Tenant context not found");
        return tid;
    }
}
