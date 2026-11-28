/** Shows which type var chooses, and where var may be used. */
public class VarRules {
    public static void main(String[] args) {
        var units = 5;
        var cents = 12_999L;
        var weight = 5 / 2.0;
        var label = "KB-" + units;
        var receipt = new StringBuilder("Order");
        var prices = new int[] {100, 250};

        System.out.println(type(units) + " " + type(cents) + " " + type(weight) + " " + type(label)
                + " " + type(receipt) + " " + type(prices));

        var total = 0;
        for (var i = 0; i < prices.length; i++) {
            total += prices[i];
        }
        for (var price : prices) {
            total += price;
        }
        System.out.println(total);

        var var = "var is not a reserved word";
        System.out.println(var);
    }

    static String type(Object value) {
        return value.getClass().getSimpleName();
    }
}
