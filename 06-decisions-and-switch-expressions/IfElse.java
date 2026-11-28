/** Shows how if and else are paired, with and without braces. */
public class IfElse {
    public static void main(String[] args) {
        System.out.println(band(0) + " " + band(3) + " " + band(10) + " " + band(250));
        System.out.println(dangling(true, false) + ", " + dangling(false, false));
        System.out.println(noBraces(0));
    }

    static String band(int quantity) {
        if (quantity <= 0) {
            return "none";
        } else if (quantity < 10) {
            return "few";
        } else if (quantity < 100) {
            return "many";
        } else {
            return "bulk";
        }
    }

    static String dangling(boolean active, boolean inStock) {
        String result = "untouched";
        if (active)
            if (inStock)
                result = "sell";
        else
            result = "else ran";
        return result;
    }

    static int noBraces(int stock) {
        int orders = 0;
        if (stock > 0)
            orders++;
            orders += 10;
        return orders;
    }
}
