package br.com.imperiosites.crm.core.usecase;

import br.com.imperiosites.crm.core.domain.entity.FinancialAccount;
import br.com.imperiosites.crm.core.domain.entity.FinancialTransaction;
import br.com.imperiosites.crm.core.domain.repository.FinancialAccountRepository;
import br.com.imperiosites.crm.core.domain.repository.FinancialTransactionRepository;
import br.com.imperiosites.crm.core.domain.repository.SubscriptionRepository;
import br.com.imperiosites.crm.infrastructure.multitenant.TenantContext;
import br.com.imperiosites.crm.infrastructure.web.dto.request.FinancialRequest.CreateTransactionRequest;
import br.com.imperiosites.crm.infrastructure.web.dto.response.FinancialResponse.CashFlowProjectionResponse;
import br.com.imperiosites.crm.infrastructure.web.dto.response.FinancialResponse.FinancialDashboardResponse;
import br.com.imperiosites.crm.infrastructure.web.dto.response.FinancialResponse.TransactionResponse;
import br.com.imperiosites.crm.shared.enums.FinancialAccountType;
import br.com.imperiosites.crm.shared.enums.TransactionStatus;
import br.com.imperiosites.crm.shared.enums.TransactionType;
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
import static org.mockito.Mockito.times;

@ExtendWith(MockitoExtension.class)
class FinancialUseCaseTest {

    @Mock
    private FinancialAccountRepository accountRepository;

    @Mock
    private FinancialTransactionRepository transactionRepository;

    @Mock
    private SubscriptionRepository subscriptionRepository;

    @InjectMocks
    private FinancialUseCase financialUseCase;

    @Captor
    private ArgumentCaptor<FinancialTransaction> transactionCaptor;

    private static final UUID TENANT_ID = UUID.randomUUID();
    private static final UUID ACCOUNT_ID = UUID.randomUUID();
    private static final UUID TRANSACTION_ID = UUID.randomUUID();
    private static final BigDecimal AMOUNT = BigDecimal.valueOf(15000);

    private FinancialAccount createAccount() {
        return new FinancialAccount(ACCOUNT_ID, TENANT_ID, "Conta Corrente",
                FinancialAccountType.RECEIVABLE, "Conta principal",
                LocalDateTime.now(), LocalDateTime.now());
    }

    private FinancialTransaction createTransaction(TransactionStatus status) {
        return new FinancialTransaction(
                TRANSACTION_ID, TENANT_ID, ACCOUNT_ID, null,
                "Serviço de consultoria", AMOUNT,
                TransactionType.INCOME, status,
                LocalDate.now().plusDays(15), null, null, null,
                false, null, LocalDateTime.now(), LocalDateTime.now());
    }

    @Test
    void createTransaction_shouldSave() {
        var request = new CreateTransactionRequest(ACCOUNT_ID, null, "Serviço de consultoria",
                AMOUNT, TransactionType.INCOME, LocalDate.now().plusDays(15),
                null, false, null);
        var account = createAccount();

        given(accountRepository.findById(ACCOUNT_ID)).willReturn(Optional.of(account));
        given(transactionRepository.save(any(FinancialTransaction.class))).willAnswer(i -> i.getArgument(0));

        try (var mockedTenant = mockStatic(TenantContext.class)) {
            mockedTenant.when(TenantContext::getTenantId).thenReturn(TENANT_ID.toString());

            TransactionResponse result = financialUseCase.createTransaction(request);

            assertThat(result.description()).isEqualTo("Serviço de consultoria");
            assertThat(result.amount()).isEqualByComparingTo(AMOUNT);
            assertThat(result.type()).isEqualTo(TransactionType.INCOME);
            assertThat(result.status()).isEqualTo(TransactionStatus.PENDING);

            then(transactionRepository).should(times(1)).save(transactionCaptor.capture());
            var saved = transactionCaptor.getValue();
            assertThat(saved.description()).isEqualTo("Serviço de consultoria");
        }
    }

    @Test
    void createTransaction_shouldThrowWhenAccountNotFound() {
        var request = new CreateTransactionRequest(ACCOUNT_ID, null, "Desc",
                BigDecimal.TEN, TransactionType.EXPENSE, null, null, false, null);

        given(accountRepository.findById(ACCOUNT_ID)).willReturn(Optional.empty());

        try (var mockedTenant = mockStatic(TenantContext.class)) {
            mockedTenant.when(TenantContext::getTenantId).thenReturn(TENANT_ID.toString());

            assertThatThrownBy(() -> financialUseCase.createTransaction(request))
                    .isInstanceOf(NotFoundException.class)
                    .hasMessageContaining("FinancialAccount");
        }
    }

    @Test
    void payTransaction_shouldMarkAsPaid() {
        var pending = createTransaction(TransactionStatus.PENDING);
        var paidAt = LocalDate.now();

        given(transactionRepository.findById(TRANSACTION_ID)).willReturn(Optional.of(pending));
        given(transactionRepository.save(any(FinancialTransaction.class))).willAnswer(i -> i.getArgument(0));

        TransactionResponse result = financialUseCase.payTransaction(TRANSACTION_ID, paidAt, "PIX");

        assertThat(result.status()).isEqualTo(TransactionStatus.PAID);
        assertThat(result.paymentMethod()).isEqualTo("PIX");
        assertThat(result.paidAt()).isNotNull();
    }

    @Test
    void payTransaction_shouldThrowWhenNotFound() {
        given(transactionRepository.findById(TRANSACTION_ID)).willReturn(Optional.empty());

        assertThatThrownBy(() -> financialUseCase.payTransaction(TRANSACTION_ID, LocalDate.now(), "BOLETO"))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("FinancialTransaction");
    }

    @Test
    void getDashboard_shouldReturnSummary() {
        var pending = createTransaction(TransactionStatus.PENDING);
        var paid = createTransaction(TransactionStatus.PAID);

        given(transactionRepository.sumByTenantIdAndType(TENANT_ID, TransactionType.INCOME))
                .willReturn(AMOUNT);
        given(transactionRepository.sumByTenantIdAndType(TENANT_ID, TransactionType.EXPENSE))
                .willReturn(BigDecimal.valueOf(5000));
        given(transactionRepository.sumByTenantIdAndTypeAndStatus(TENANT_ID, TransactionType.INCOME, TransactionStatus.PAID))
                .willReturn(BigDecimal.valueOf(10000));
        given(transactionRepository.sumByTenantIdAndTypeAndStatus(TENANT_ID, TransactionType.EXPENSE, TransactionStatus.PAID))
                .willReturn(BigDecimal.valueOf(3000));
        given(transactionRepository.sumByTenantIdAndTypeAndStatus(TENANT_ID, TransactionType.INCOME, TransactionStatus.PENDING))
                .willReturn(BigDecimal.valueOf(5000));
        given(transactionRepository.findOverdue(eq(TENANT_ID), any(LocalDate.class)))
                .willReturn(List.of());
        given(transactionRepository.findByTenantId(TENANT_ID)).willReturn(List.of(pending, paid));
        given(transactionRepository.sumByTenantIdAndTypeAndStatusAndDueDateBetween(
                eq(TENANT_ID), any(), any(), any(LocalDate.class), any(LocalDate.class)))
                .willReturn(BigDecimal.ZERO);

        try (var mockedTenant = mockStatic(TenantContext.class)) {
            mockedTenant.when(TenantContext::getTenantId).thenReturn(TENANT_ID.toString());

            FinancialDashboardResponse result = financialUseCase.getDashboard();

            assertThat(result.totalReceivables()).isEqualByComparingTo(AMOUNT);
            assertThat(result.totalPayables()).isEqualByComparingTo(BigDecimal.valueOf(5000));
            assertThat(result.balance()).isEqualByComparingTo(BigDecimal.valueOf(7000));
            assertThat(result.overdueCount()).isZero();
            assertThat(result.recentTransactions()).hasSize(2);
        }
    }

    @Test
    void getCashFlow_shouldReturnProjections() {
        var start = LocalDate.now();
        var end = start.plusDays(30);
        var tx = new FinancialTransaction(
                UUID.randomUUID(), TENANT_ID, ACCOUNT_ID, null,
                "Receita esperada", BigDecimal.valueOf(5000),
                TransactionType.INCOME, TransactionStatus.PENDING,
                start.plusDays(5), null, null, null,
                false, null, LocalDateTime.now(), LocalDateTime.now());

        given(transactionRepository.findByTenantIdAndDueDateBetween(TENANT_ID, start, end))
                .willReturn(List.of(tx));

        try (var mockedTenant = mockStatic(TenantContext.class)) {
            mockedTenant.when(TenantContext::getTenantId).thenReturn(TENANT_ID.toString());

            CashFlowProjectionResponse result = financialUseCase.getCashFlow(start, end);

            assertThat(result.startDate()).isEqualTo(start);
            assertThat(result.endDate()).isEqualTo(end);
            assertThat(result.projectedIncome()).isEqualByComparingTo(BigDecimal.valueOf(5000));
            assertThat(result.items()).hasSize(31);
        }
    }
}
