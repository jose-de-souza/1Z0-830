/** Tracks calls while passing values into a helper method and returning text. */
public class MethodsExample {
    /*
     * Execution and data-flow notes:
     * Read this example from main downward. Before each statement, identify the
     * current values; after it, identify which value changed, was returned, or
    * was sent to another method.
     */
    private static int calls;

    public static void main(String[] args) {
        // Arguments become the helper's parameter values; its return value is printed.
        System.out.println(describe("Ada", 3));
        System.out.println("calls=" + calls);
        short small = 3;
        Integer boxed = 3;
        System.out.println("overloads=" + choose(3) + "," + choose(small)
            + "," + choose(boxed) + "," + choose());
        StringBuilder original = new StringBuilder("A");
        mutateAndReassign(original);
        System.out.println("caller builder=" + original);
    }

    /** Creates one description and records that this method was entered. */
    static String describe(String name, int level) {
        calls++;
        return name + " is at level " + level;
    }

    static String choose(int value) { return "int"; }
    static String choose(long value) { return "long"; }
    static String choose(Integer value) { return "Integer"; }
    static String choose(int... values) { return "varargs"; }

    static void mutateAndReassign(StringBuilder value) {
        value.append("B");
        value = new StringBuilder("replacement");
        value.append("C");
    }
}