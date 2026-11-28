/** Shows which members a record may declare. */
public class RecordMembers {
    record LineItem(String sku, int quantity, long unitCents) {
        static final int MAX_QUANTITY = 99;

        LineItem {
            if (quantity < 1 || quantity > MAX_QUANTITY) {
                throw new IllegalArgumentException("quantity must be 1 to " + MAX_QUANTITY);
            }
            sku = sku.strip().toUpperCase();
        }

        LineItem(String sku, long unitCents) {
            this(sku, 1, unitCents);
        }

        static LineItem sample(String sku) {
            return new LineItem(sku, 0L);
        }

        long totalCents() {
            return quantity * unitCents;
        }

        @Override
        public String sku() {
            return "SKU-" + sku;
        }
    }

    public static void main(String[] args) {
        LineItem keyboards = new LineItem(" kb-1 ", 2, 12_999);
        LineItem cable = new LineItem("cb-7", 499);

        System.out.println(keyboards);
        System.out.println(keyboards.sku() + " costs " + keyboards.totalCents());
        System.out.println(cable.quantity() + " cable, sample costs " + LineItem.sample("st-1").totalCents());
        try {
            new LineItem("kb-1", 100, 12_999);
        } catch (IllegalArgumentException e) {
            System.out.println("rejected: " + e.getMessage());
        }
    }
}
