import java.math.BigDecimal;
import java.math.RoundingMode;

public class PurchaseTotals {
    public static void main(String[] args) {
        if (args.length == 0) {
            System.err.println("请提供明细，格式为 单价:数量");
            System.exit(1);
        }

        BigDecimal total = BigDecimal.ZERO;
        try {
            for (String argument : args) {
                total = total.add(subtotal(argument));
            }
            System.out.println(total.setScale(2, RoundingMode.UNNECESSARY));
        } catch (IllegalArgumentException exception) {
            System.err.println(exception.getMessage());
            System.exit(1);
        }
    }

    private static BigDecimal subtotal(String argument) {
        String[] parts = argument.split(":", -1);
        if (parts.length != 2 || !parts[0].matches("[0-9]+(\\.[0-9]{1,2})?")) {
            throw new IllegalArgumentException("明细格式无效：" + argument);
        }

        BigDecimal price = new BigDecimal(parts[0]);
        int quantity;
        try {
            quantity = Integer.parseInt(parts[1]);
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("数量应为正整数：" + argument, exception);
        }

        if (price.signum() <= 0 || quantity <= 0) {
            throw new IllegalArgumentException("单价和数量都要大于零：" + argument);
        }
        return price.multiply(BigDecimal.valueOf(quantity));
    }
}
