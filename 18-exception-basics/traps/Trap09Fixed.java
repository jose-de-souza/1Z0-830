// expect: throws java.lang.IllegalArgumentException
// > could not close: close failed
public class Trap09Fixed {
    static void close() {
        throw new IllegalStateException("close failed");
    }

    public static void main(String[] args) {
        try {
            throw new IllegalArgumentException("order is invalid");
        } finally {
            try {
                close();
            } catch (IllegalStateException problem) {
                System.out.println("could not close: " + problem.getMessage());
            }
        }
    }
}
