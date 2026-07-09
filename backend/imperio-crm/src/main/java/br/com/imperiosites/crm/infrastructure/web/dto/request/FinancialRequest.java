package br.com.imperiosites.crm.infrastructure.web.dto.request;

import br.com.imperiosites.crm.shared.enums.FinancialAccountType;
import br.com.imperiosites.crm.shared.enums.TransactionType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public final class FinancialRequest {

    private FinancialRequest() {}

    public record CreateAccountRequest(
            @NotBlank String name,
            @NotNull FinancialAccountType type,
            String description
    ) {}

    public record UpdateAccountRequest(
            String name,
            String description
    ) {}

    public record CreateTransactionRequest(
            @NotNull UUID accountId,
            UUID dealId,
            @NotBlank String description,
            @NotNull @PositiveOrZero BigDecimal amount,
            @NotNull TransactionType type,
            LocalDate dueDate,
            String paymentMethod,
            boolean recurring,
            String recurringInterval
    ) {}

    public record PayTransactionRequest(
            LocalDate paidAt,
            String paymentMethod
    ) {}
}
