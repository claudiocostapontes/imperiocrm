package br.com.imperiosites.crm.core.domain.entity;

import br.com.imperiosites.crm.shared.enums.SubscriptionStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record Subscription(
        UUID id,
        UUID tenantId,
        UUID companyId,
        String plan,
        SubscriptionStatus status,
        BigDecimal amount,
        String billingCycle,
        LocalDateTime nextBillingAt,
        LocalDateTime trialEndsAt,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public Subscription {
        if (plan == null || plan.isBlank()) throw new IllegalArgumentException("plan cannot be blank");
        if (amount == null || amount.compareTo(BigDecimal.ZERO) < 0) throw new IllegalArgumentException("amount must be non-negative");
        if (status == null) status = SubscriptionStatus.TRIAL;
        if (billingCycle == null) billingCycle = "MONTHLY";
    }
}
