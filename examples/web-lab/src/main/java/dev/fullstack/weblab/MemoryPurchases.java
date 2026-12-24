package dev.fullstack.weblab;

import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import static dev.fullstack.weblab.LabModels.Purchase;
import static dev.fullstack.weblab.LabModels.Status;

@Repository
class MemoryPurchases {
    private final AtomicLong ids = new AtomicLong(1);
    private final Map<Long, Purchase> rows = new ConcurrentHashMap<>(Map.of(
            1L, new Purchase(1, "离心管", "39.80", Status.DRAFT, Instant.parse("2026-12-24T02:00:00Z"))
    ));

    Optional<Purchase> find(long id) {
        return Optional.ofNullable(rows.get(id));
    }

    Purchase insert(String title, BigDecimal amount) {
        long id = ids.incrementAndGet();
        var purchase = new Purchase(id, title.strip(),
                amount.setScale(2, RoundingMode.UNNECESSARY).toPlainString(), Status.DRAFT, Instant.now());
        rows.put(id, purchase);
        return purchase;
    }

    List<Purchase> findAll() {
        return List.copyOf(rows.values());
    }
}
