/** Exercises order method calls and parameter passing. */
public class OrderAssemblyApplication {
    public static void main(String[] arguments) {
        OrderDraft draft = new OrderDraft("ORD-108");
        OrderMethodService.addItems(draft, "KB-21", "MS-10");
        OrderMethodService.applyPromotionAndReassign(draft);

        short smallQuantity = 2;
        Integer boxedQuantity = 3;

        System.out.println("Draft: " + draft.summary());
        System.out.println("Routes: "
                + OrderMethodService.quantityRoute(1) + ","
                + OrderMethodService.quantityRoute(smallQuantity) + ","
                + OrderMethodService.quantityRoute(4L) + ","
                + OrderMethodService.quantityRoute(boxedQuantity) + ","
                + OrderMethodService.quantityRoute());
        System.out.println("Line total: "
                + OrderMethodService.lineTotal(12_999L, 2) + " cents");
    }
}