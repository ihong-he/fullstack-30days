package dev.fullstack.procurement;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

import static dev.fullstack.procurement.PurchaseModels.*;

@RestController
@RequestMapping("/api/purchases")
class PurchaseController {
    private final PurchaseService service;

    PurchaseController(PurchaseService service) {
        this.service = service;
    }

    @PostMapping
    ResponseEntity<PurchaseView> create(@Valid @RequestBody CreatePurchase body) {
        var purchase = service.create(body);
        return ResponseEntity.created(URI.create("/api/purchases/" + purchase.id()))
                .body(purchase);
    }

    @GetMapping
    PurchasePage list(
            @RequestParam(defaultValue = "1") @Min(1) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size,
            @RequestParam(required = false) PurchaseStatus status
    ) {
        return service.list(page, size, status);
    }

    @GetMapping("/{id}")
    PurchaseView get(@PathVariable @Positive long id) {
        return service.get(id);
    }

    @PostMapping("/{id}/transitions")
    PurchaseView transition(@PathVariable @Positive long id, @Valid @RequestBody ChangeStatus body) {
        return service.changeStatus(id, body);
    }

    @GetMapping("/{id}/history")
    List<TransitionView> history(@PathVariable @Positive long id) {
        return service.history(id);
    }
}
