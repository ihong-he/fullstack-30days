public class Day06Debug {
    public static void main(String[] args) {
        int index = args.length == 0 ? 0 : Integer.parseInt(args[0]);
        int[] quantities = {5, 9};
        System.out.println(pickQuantity(quantities, index));
    }

    static int pickQuantity(int[] quantities, int index) {
        if (index < 0 || index >= quantities.length) {
            throw new IllegalArgumentException("明细下标超出范围：" + index);
        }
        return quantities[index];
    }
}
