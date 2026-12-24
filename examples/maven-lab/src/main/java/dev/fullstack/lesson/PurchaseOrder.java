package dev.fullstack.lesson;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

record PurchaseOrder(String title, List<Line> lines) {
    PurchaseOrder {
        if (title == null || title.isBlank() || lines == null || lines.isEmpty()) {
            throw new IllegalArgumentException("标题和明细必填");
        }
        title = title.strip();
        lines = List.copyOf(lines);
    }

    BigDecimal total() {
        return lines.stream()
                .map(Line::subtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.UNNECESSARY);
    }

    record Line(String sku, int quantity, BigDecimal unitPrice) {
        Line {
            if (sku == null || sku.isBlank() || quantity <= 0
                    || unitPrice == null || unitPrice.signum() <= 0 || unitPrice.scale() > 2) {
                throw new IllegalArgumentException("明细编码、数量或金额无效");
            }
            sku = sku.strip();
        }

        BigDecimal subtotal() {
            return unitPrice.multiply(BigDecimal.valueOf(quantity));
        }
    }
}
