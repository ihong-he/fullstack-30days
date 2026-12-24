public class Day03Batches {
    public static void main(String[] args) {
        int[] quantities = {4, 0, 7, -1, 2};
        int valid = 0;
        int invalid = 0;
        int total = 0;

        for (int quantity : quantities) {
            if (quantity <= 0 || quantity > 1000) {
                invalid++;
                continue;
            }
            valid++;
            total += quantity;
        }

        String label = switch (valid) {
            case 0 -> "没有有效明细";
            case 1 -> "单条明细";
            default -> "多条明细";
        };
        System.out.printf("%s，有效 %d 条，无效 %d 条，总件数 %d%n",
                label, valid, invalid, total);
    }
}
