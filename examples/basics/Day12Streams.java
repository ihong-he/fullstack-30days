import java.util.List;
import java.util.Optional;

public class Day12Streams {
    record Line(String sku, int quantity) {}

    public static void main(String[] args) {
        var lines = List.of(new Line("A", 3), new Line("B", 0), new Line("A", 2));

        List<String> codes = lines.stream()
                .filter(line -> line.quantity() > 0)
                .map(Line::sku)
                .distinct()
                .toList();

        int total = lines.stream()
                .filter(line -> line.quantity() > 0)
                .mapToInt(Line::quantity)
                .sum();

        Optional<Line> firstB = lines.stream()
                .filter(line -> line.quantity() > 0 && line.sku().equals("B"))
                .findFirst();

        System.out.println(codes);
        System.out.println(total);
        System.out.println(firstB.map(Line::quantity).orElse(0));
    }
}
