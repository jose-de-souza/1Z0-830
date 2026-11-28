/** Shows promotion, integer division, increments, overflow and short-circuit evaluation. */
public class Expressions {
    private static int checks;

    public static void main(String[] args) {
        System.out.println("7 / 2 = " + (7 / 2));
        System.out.println("7 / 2.0 = " + (7 / 2.0));
        System.out.println("-7 % 2 = " + (-7 % 2));

        int count = 5;
        int before = count++;
        int after = ++count;
        System.out.println("before = " + before + ", after = " + after + ", count = " + count);

        long wrong = 12_999 * 200_000;
        long right = 12_999L * 200_000;
        System.out.println("12_999 * 200_000 as int: " + wrong);
        System.out.println("12_999L * 200_000 as long: " + right);

        boolean active = false;
        boolean shortCircuit = active && inStock();
        System.out.println("&& evaluated the right side " + checks + " times: " + shortCircuit);
        boolean both = active & inStock();
        System.out.println("& evaluated the right side " + checks + " time: " + both);
    }

    private static boolean inStock() {
        checks++;
        return true;
    }
}
