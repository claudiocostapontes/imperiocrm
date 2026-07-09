package br.com.imperiosites.crm.infrastructure.web.controller;

import br.com.imperiosites.crm.core.usecase.FinancialUseCase;
import br.com.imperiosites.crm.infrastructure.web.dto.request.FinancialRequest.CreateAccountRequest;
import br.com.imperiosites.crm.infrastructure.web.dto.request.FinancialRequest.CreateTransactionRequest;
import br.com.imperiosites.crm.infrastructure.web.dto.request.FinancialRequest.PayTransactionRequest;
import br.com.imperiosites.crm.infrastructure.web.dto.request.FinancialRequest.UpdateAccountRequest;
import br.com.imperiosites.crm.infrastructure.web.dto.response.FinancialResponse.AccountResponse;
import br.com.imperiosites.crm.infrastructure.web.dto.response.FinancialResponse.CashFlowProjectionResponse;
import br.com.imperiosites.crm.infrastructure.web.dto.response.FinancialResponse.FinancialDashboardResponse;
import br.com.imperiosites.crm.infrastructure.web.dto.response.FinancialResponse.SubscriptionResponse;
import br.com.imperiosites.crm.infrastructure.web.dto.response.FinancialResponse.TransactionResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Tag(name = "Financeiro")
@RestController
@RequestMapping("/api/financial")
@PreAuthorize("isAuthenticated()")
public class FinancialController {

    private final FinancialUseCase financialUseCase;

    public FinancialController(FinancialUseCase financialUseCase) {
        this.financialUseCase = financialUseCase;
    }

    @Operation(summary = "Get financial dashboard")
    @GetMapping("/dashboard")
    public ResponseEntity<FinancialDashboardResponse> getDashboard() {
        return ResponseEntity.ok(financialUseCase.getDashboard());
    }

    @Operation(summary = "List all accounts")
    @GetMapping("/accounts")
    public ResponseEntity<List<AccountResponse>> listAccounts() {
        return ResponseEntity.ok(financialUseCase.listAccounts());
    }

    @Operation(summary = "Get account by id")
    @GetMapping("/accounts/{id}")
    public ResponseEntity<AccountResponse> getAccount(@PathVariable UUID id) {
        return ResponseEntity.ok(financialUseCase.getAccount(id));
    }

    @Operation(summary = "Create a new account")
    @PostMapping("/accounts")
    public ResponseEntity<AccountResponse> createAccount(@Valid @RequestBody CreateAccountRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(financialUseCase.createAccount(request));
    }

    @Operation(summary = "Update an account")
    @PutMapping("/accounts/{id}")
    public ResponseEntity<AccountResponse> updateAccount(@PathVariable UUID id,
                                                          @Valid @RequestBody UpdateAccountRequest request) {
        return ResponseEntity.ok(financialUseCase.updateAccount(id, request));
    }

    @Operation(summary = "Delete an account")
    @DeleteMapping("/accounts/{id}")
    public ResponseEntity<Void> deleteAccount(@PathVariable UUID id) {
        financialUseCase.deleteAccount(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "List transactions with optional filters")
    @GetMapping("/transactions")
    public ResponseEntity<List<TransactionResponse>> listTransactions(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(financialUseCase.listTransactions(status, type, startDate, endDate));
    }

    @Operation(summary = "Get transaction by id")
    @GetMapping("/transactions/{id}")
    public ResponseEntity<TransactionResponse> getTransaction(@PathVariable UUID id) {
        return ResponseEntity.ok(financialUseCase.getTransaction(id));
    }

    @Operation(summary = "Create a new transaction")
    @PostMapping("/transactions")
    public ResponseEntity<TransactionResponse> createTransaction(@Valid @RequestBody CreateTransactionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(financialUseCase.createTransaction(request));
    }

    @Operation(summary = "Mark transaction as paid")
    @PostMapping("/transactions/{id}/pay")
    public ResponseEntity<TransactionResponse> payTransaction(@PathVariable UUID id,
                                                               @Valid @RequestBody PayTransactionRequest request) {
        return ResponseEntity.ok(financialUseCase.payTransaction(id, request.paidAt(), request.paymentMethod()));
    }

    @Operation(summary = "Cancel a transaction")
    @PostMapping("/transactions/{id}/cancel")
    public ResponseEntity<TransactionResponse> cancelTransaction(@PathVariable UUID id) {
        return ResponseEntity.ok(financialUseCase.cancelTransaction(id));
    }

    @Operation(summary = "Delete a transaction")
    @DeleteMapping("/transactions/{id}")
    public ResponseEntity<Void> deleteTransaction(@PathVariable UUID id) {
        financialUseCase.deleteTransaction(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Get cash flow projection")
    @GetMapping("/cash-flow")
    public ResponseEntity<CashFlowProjectionResponse> getCashFlow(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(financialUseCase.getCashFlow(startDate, endDate));
    }

    @Operation(summary = "Generate boleto code for a transaction")
    @PostMapping("/transactions/{id}/boleto")
    public ResponseEntity<Map<String, String>> generateBoleto(@PathVariable UUID id) {
        var boleto = financialUseCase.generateBoleto(id);
        return ResponseEntity.ok(Map.of("boleto_code", boleto));
    }

    @Operation(summary = "List subscriptions")
    @GetMapping("/subscriptions")
    public ResponseEntity<List<SubscriptionResponse>> listSubscriptions() {
        return ResponseEntity.ok(financialUseCase.listSubscriptions());
    }

    @Operation(summary = "Get subscription by id")
    @GetMapping("/subscriptions/{id}")
    public ResponseEntity<SubscriptionResponse> getSubscription(@PathVariable UUID id) {
        return ResponseEntity.ok(financialUseCase.getSubscription(id));
    }
}
