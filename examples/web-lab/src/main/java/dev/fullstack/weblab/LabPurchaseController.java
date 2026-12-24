package dev.fullstack.weblab;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

import static dev.fullstack.weblab.LabModels.*;

@RestController
@RequestMapping("/api/purchases")
class LabPurchaseController {
    private final LabPurchaseService service;

    LabPurchaseController(LabPurchaseService service) {
        this.service = service;
    }

    @GetMapping("/{id}")
    Purchase get(@PathVariable @Positive long id) {
        return service.get(id);
    }

    @PostMapping
    ResponseEntity<Purchase> create(@Valid @RequestBody CreatePurchase body) {
        var purchase = service.create(body);
        return ResponseEntity.created(URI.create("/api/purchases/" + purchase.id())).body(purchase);
    }

    @GetMapping
    Page list(
            @RequestParam(defaultValue = "1") @Min(1) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size,
            @RequestParam(required = false) Status status
    ) {
        return service.list(page, size, status);
    }
}
