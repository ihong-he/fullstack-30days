package dev.fullstack.procurement;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static dev.fullstack.procurement.PurchaseModels.*;

@Service
class PurchaseService {
    private final PurchaseRepository repository;

    PurchaseService(PurchaseRepository repository) {
        this.repository = repository;
    }

    public PurchaseView get(long id) {
        return repository.find(id).orElseThrow(() -> ApiProblem.notFound(id));
    }

    @Transactional
    public PurchaseView create(CreatePurchase request) {
        return get(repository.insert(request));
    }

    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public PurchasePage list(int page, int size, PurchaseStatus status) {
        return repository.list(page, size, status);
    }

    @Transactional
    public PurchaseView changeStatus(long id, ChangeStatus command) {
        var current = get(id);
        PurchaseStatus target = command.target();
        if (!current.status().canMoveTo(target)) {
            throw ApiProblem.conflict("当前状态不允许执行该操作");
        }

        String reason = command.reason() == null ? "" : command.reason().strip();
        if (target == PurchaseStatus.REJECTED && reason.isBlank()) {
            throw ApiProblem.invalidReason();
        }
        if (repository.changeStatus(id, current.status(), target) != 1) {
            throw ApiProblem.conflict("申请状态已被修改，请刷新");
        }

        repository.addTransition(id, current.status(), target, "local-demo", reason);
        return get(id);
    }

    public List<TransitionView> history(long id) {
        get(id);
        return repository.history(id);
    }
}
