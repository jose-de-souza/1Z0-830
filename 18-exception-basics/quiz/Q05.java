// expect: throws java.lang.UnsupportedOperationException
// > try
// > catch
// > finally
public class Q05 {
    static void step() {
        try {
            System.out.println("try");
            throw new IllegalArgumentException("A");
        } catch (IllegalArgumentException problem) {
            System.out.println("catch");
            throw new IllegalStateException("B");
        } finally {
            System.out.println("finally");
            throw new UnsupportedOperationException("C");
        }
    }

    public static void main(String[] args) {
        step();
        System.out.println("done");
    }
}
