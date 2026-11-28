/** Shows which catch block runs: the first one whose type fits the exception. */
public class CatchBlocks {
    static String store(String text) {
        try {
            int value = Integer.parseInt(text.strip());
            int[] slots = new int[2];
            slots[value] = 100 / value;
            return "stored " + slots[value] + " in slot " + value;
        } catch (NumberFormatException problem) {
            return "not a number";
        } catch (ArithmeticException | ArrayIndexOutOfBoundsException problem) {
            return problem.getClass().getSimpleName();
        } catch (RuntimeException problem) {
            return "other: " + problem.getClass().getSimpleName();
        }
    }

    public static void main(String[] args) {
        System.out.println(store(" 1 "));
        System.out.println(store("one"));
        System.out.println(store("0"));
        System.out.println(store("5"));
        System.out.println(store(null));

        try {
            System.out.println("before");
            Object value = Integer.valueOf(7);
            String text = (String) value;
            System.out.println("skipped " + text);
        } catch (ClassCastException problem) {
            System.out.println("caught");
        }
        System.out.println("after");
    }
}
