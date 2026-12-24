import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;

public class Day05Money {
    public static void main(String[] args) {
        String title = "  离心管  ".strip();
        BigDecimal price = new BigDecimal("19.95");
        BigDecimal subtotal = price.multiply(BigDecimal.valueOf(3));
        BigDecimal payable = subtotal.multiply(new BigDecimal("0.90"))
                .setScale(2, RoundingMode.HALF_UP);

        LocalDate requiredBy = LocalDate.parse("2026-12-28");
        Instant submittedAt = Instant.parse("2026-12-24T02:00:00Z");

        System.out.println("离心管".equals(title));
        System.out.println(payable.toPlainString());
        System.out.println(requiredBy);
        System.out.println(submittedAt);
    }
}
