package dev.fullstack.weblab;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

final class LabModels {
    private LabModels() {}

    enum Status { DRAFT, SUBMITTED, APPROVED, REJECTED }

    record CreatePurchase(
            @NotBlank @Size(max = 120) String title,
            @NotNull @DecimalMin("0.01") @Digits(integer = 10, fraction = 2) BigDecimal amount
    ) {}

    record Purchase(long id, String title, String amount, Status status, Instant createdAt) {}

    record Page(List<Purchase> items, int page, int size, long total) {}
}
