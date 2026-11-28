// expect: throws java.lang.ClassCastException
// > inner try
// > inner finally
// > outer finally
public class Q08 {
    static void inner() {
        try {
            System.out.println("inner try");
            Object text = "kb";
            Integer number = (Integer) text;
            System.out.println("inner end " + number);
        } catch (ArithmeticException problem) {
            System.out.println("inner catch");
        } finally {
            System.out.println("inner finally");
        }
        System.out.println("inner after");
    }

    static void outer() {
        try {
            inner();
            System.out.println("outer end");
        } finally {
            System.out.println("outer finally");
        }
    }

    public static void main(String[] args) {
        outer();
        System.out.println("main end");
    }
}
