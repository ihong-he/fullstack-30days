import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class Day11ReadTitle {
    public static void main(String[] args) {
        if (args.length != 1) {
            System.err.println("请提供一个文件路径");
            System.exit(1);
        }

        try {
            System.out.println(readTitle(Path.of(args[0])));
        } catch (IOException | IllegalArgumentException exception) {
            System.err.println("读取失败：" + exception.getMessage());
            System.exit(1);
        }
    }

    static String readTitle(Path file) throws IOException {
        try (var reader = Files.newBufferedReader(file)) {
            String line = reader.readLine();
            if (line == null || line.isBlank()) {
                throw new IllegalArgumentException("首行没有标题");
            }
            return line.strip();
        }
    }
}
