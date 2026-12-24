public class Day04Boxes {
    public static void main(String[] args) {
        for (int quantity : new int[]{0, 12, 13, 25}) {
            System.out.println(quantity + " 件需要 " + boxesNeeded(quantity, 12) + " 箱");
        }
    }

    static int boxesNeeded(int count, int capacity) {
        if (count < 0 || capacity <= 0) {
            throw new IllegalArgumentException("数量不能为负数，容量必须大于零");
        }
        int fullBoxes = count / capacity;
        return fullBoxes + (count % capacity == 0 ? 0 : 1);
    }
}
