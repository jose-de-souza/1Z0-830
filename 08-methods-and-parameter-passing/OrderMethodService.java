/** Provides order operations with distinct method and parameter behaviors. */
public final class OrderMethodService {
    private OrderMethodService() {
    }

    public static String quantityRoute(int quantity) {
        return "int";
    }

    public static String quantityRoute(long quantity) {
        return "long";
    }

    public static String quantityRoute(Integer quantity) {
        return "Integer";
    }

    public static String quantityRoute(int... quantities) {
        return "varargs(" + quantities.length + ")";
    }

    public static void addItems(OrderDraft draft, String... skus) {
        for (String sku : skus) {
            draft.addSku(sku);
        }
    }

    public static void applyPromotionAndReassign(OrderDraft draft) {
        draft.addSku("PROMO-CABLE");
        draft = new OrderDraft("INTERNAL-ONLY");
        draft.addSku("HIDDEN-ITEM");
    }

    public static long lineTotal(long unitPriceInCents, int quantity) {
        return unitPriceInCents * quantity;
    }
}