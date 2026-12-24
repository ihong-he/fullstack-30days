public class Day02Types {
    public static void main(String[] args) {
        String sku = "R-001";
        int quantity = Integer.parseInt("25");
        int capacity = 12;
        long requestId = 3000000000L;
        boolean needsApproval = quantity > 20;

        System.out.println("物料 " + sku + "，申请 #" + requestId);
        System.out.println(quantity / capacity + " 箱，余 " + quantity % capacity + " 件");
        System.out.println("需要审批：" + needsApproval);
        System.out.println("每箱平均：" + ((double) quantity / 2));
    }
}
