// expect: throws java.lang.ArithmeticException
// > Subtotal: 9995
// > Discount: 1499
// > Total: 8496
// > Packages: 2
// > Order O-902
// > Total: 1000
// > Packages: 1
/** Model solution of the practice lab. */
public class ReceiptWriter {
    static final int UNITS_PER_PACKAGE = 4;

    static String receipt(String orderId, int unitCents, int quantity, int discountPercent) {
        int subtotal = Math.multiplyExact(unitCents, quantity);
        int percent = Math.clamp(discountPercent, 0, 100);
        int discount = Math.toIntExact(Math.round(subtotal * percent / 100.0));
        int total = subtotal - discount;
        int packages = Math.ceilDiv(quantity, UNITS_PER_PACKAGE);

        StringBuilder text = new StringBuilder();
        text.append("Order ").append(orderId).append('\n');
        text.append("Subtotal: ").append(subtotal).append('\n');
        text.append("Discount: ").append(discount).append('\n');
        text.append("Total: ").append(total).append('\n');
        text.append("Packages: ").append(packages);

        if (discount == 0) {
            int start = text.indexOf("Discount");
            text.delete(start, text.indexOf("\n", start) + 1);
        }
        text.insert(0, "RECEIPT\n");
        return text.toString();
    }

    public static void main(String[] args) {
        System.out.println(receipt("O-901", 1_999, 5, 15));
        System.out.println(receipt("O-902", 250, 4, 0));
        System.out.println(receipt("O-903", 1_000_000, 3_000, 10));
    }
}
