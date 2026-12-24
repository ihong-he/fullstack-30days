package dev.fullstack.procurement;

public enum PurchaseStatus {
    DRAFT, SUBMITTED, APPROVED, REJECTED;

    boolean canMoveTo(PurchaseStatus next) {
        return switch (this) {
            case DRAFT -> next == SUBMITTED;
            case SUBMITTED -> next == APPROVED || next == REJECTED;
            case APPROVED, REJECTED -> false;
        };
    }
}
