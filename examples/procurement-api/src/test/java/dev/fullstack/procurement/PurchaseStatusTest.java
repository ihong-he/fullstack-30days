package dev.fullstack.procurement;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PurchaseStatusTest {
    @Test
    void draftCanBeSubmitted() {
        assertTrue(PurchaseStatus.DRAFT.canMoveTo(PurchaseStatus.SUBMITTED));
        assertFalse(PurchaseStatus.DRAFT.canMoveTo(PurchaseStatus.APPROVED));
    }

    @Test
    void onlySubmittedRequestsCanBeDecided() {
        assertTrue(PurchaseStatus.SUBMITTED.canMoveTo(PurchaseStatus.APPROVED));
        assertTrue(PurchaseStatus.SUBMITTED.canMoveTo(PurchaseStatus.REJECTED));
        assertFalse(PurchaseStatus.APPROVED.canMoveTo(PurchaseStatus.REJECTED));
        assertFalse(PurchaseStatus.REJECTED.canMoveTo(PurchaseStatus.SUBMITTED));
    }
}
