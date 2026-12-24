package dev.fullstack.lesson;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PurchaseOrderTest {
    @Test
    void totalsValidLines() {
        var lines = List.of(
                new PurchaseOrder.Line("A", 3, new BigDecimal("19.95")),
                new PurchaseOrder.Line("B", 5, new BigDecimal("2.10"))
        );
        assertEquals(new BigDecimal("70.35"), new PurchaseOrder("收货单", lines).total());
    }

    @Test
    void rejectsInvalidLineAndEmptyOrder() {
        assertThrows(IllegalArgumentException.class,
                () -> new PurchaseOrder.Line("A", 0, new BigDecimal("1.00")));
        assertThrows(IllegalArgumentException.class,
                () -> new PurchaseOrder("空单", List.of()));
    }

    @Test
    void preservesItsLinesWhenTheCallerMutatesTheInputList() {
        var lines = new ArrayList<>(List.of(new PurchaseOrder.Line("A", 2, BigDecimal.ONE)));
        var order = new PurchaseOrder("明细", lines);
        lines.clear();
        assertEquals(new BigDecimal("2.00"), order.total());
    }
}
