import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class Day10Collections {
    record Line(String sku, int quantity) {}

    public static void main(String[] args) {
        List<Line> lines = List.of(new Line("R-001", 2),
                new Line("R-002", 4), new Line("R-001", 3));
        Set<String> codes = new LinkedHashSet<>();
        Map<String, Integer> totals = new LinkedHashMap<>();

        for (Line line : lines) {
            codes.add(line.sku());
            totals.merge(line.sku(), line.quantity(), Integer::sum);
        }

        System.out.println("明细数：" + lines.size());
        System.out.println("不同物料：" + codes);
        System.out.println("合计：" + totals);
    }
}
