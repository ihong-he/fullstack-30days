package dev.fullstack.procurement;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

final class PurchaseModels {
    private PurchaseModels() {}

    record CreatePurchase(
            @NotBlank @Size(max = 120) String title,
            @NotNull @DecimalMin("0.01") @Digits(integer = 10, fraction = 2) BigDecimal amount
    ) {}

    record ChangeStatus(
            @NotNull PurchaseStatus target,
            @Size(max = 300) String reason
    ) {}

    record PurchaseView(long id, String title, String amount, PurchaseStatus status, Instant createdAt) {}

    record PurchasePage(List<PurchaseView> items, int page, int size, long total) {}

    record TransitionView(
            long id, PurchaseStatus from, PurchaseStatus to, String actor, String reason, Instant occurredAt
    ) {}
}
