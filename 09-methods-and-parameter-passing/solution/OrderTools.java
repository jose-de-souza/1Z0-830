// expect: output
// > 0 499 3500
// > 3 units, 3 cents, 51 units, sku 3
// > 1200 3000 4200
// > SKU-KB-21 KB-21
/** Model solution of the practice lab. */
public class OrderTools {
    static long total(long... cents) {
        long sum = 0;
        for (long amount : cents) {
            sum += amount;
        }
        return sum;
    }

    static String describe(int units) {
        return units + " units";
    }

    static String describe(long cents) {
        return cents + " cents";
    }

    static String describe(String sku) {
        return "sku " + sku;
    }

    static void addTax(long[] cents, int percent) {
        for (int i = 0; i < cents.length; i++) {
            cents[i] += cents[i] * percent / 100;
        }
    }

    static String withPrefix(String sku) {
        sku = "SKU-" + sku;
        return sku;
    }

    public static void main(String[] args) {
        long[] prices = {1_000, 2_500};
        String sku = "KB-21";

        System.out.println(total() + " " + total(499) + " " + total(prices));
        System.out.println(describe(3) + ", " + describe(3L) + ", " + describe('3') + ", " + describe("3"));
        addTax(prices, 20);
        System.out.println(prices[0] + " " + prices[1] + " " + total(prices));
        System.out.println(withPrefix(sku) + " " + sku);
    }
}
