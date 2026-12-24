package dev.fullstack.weblab;

import org.springframework.stereotype.Service;

import java.util.Comparator;

import static dev.fullstack.weblab.LabModels.*;

@Service
class LabPurchaseService {
    private final MemoryPurchases repository;

    LabPurchaseService(MemoryPurchases repository) {
        this.repository = repository;
    }

    Purchase get(long id) {
        return repository.find(id).orElseThrow(() -> new PurchaseNotFound(id));
    }

    Purchase create(CreatePurchase request) {
        return repository.insert(request.title(), request.amount());
    }

    Page list(int page, int size, Status status) {
        var matches = repository.findAll().stream()
                .filter(purchase -> status == null || purchase.status() == status)
                .sorted(Comparator.comparing(Purchase::createdAt).thenComparing(Purchase::id).reversed())
                .toList();

        long offset = (long) (page - 1) * size;
        int from = (int) Math.min(offset, matches.size());
        int to = (int) Math.min((long) from + size, matches.size());
        return new Page(matches.subList(from, to), page, size, matches.size());
    }
}
