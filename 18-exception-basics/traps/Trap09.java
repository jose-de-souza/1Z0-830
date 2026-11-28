// expect: throws java.lang.IllegalStateException
public class Trap09 {
    static void close() {
        throw new IllegalStateException("close failed");
    }

    public static void main(String[] args) {
        try {
            throw new IllegalArgumentException("order is invalid");
        } finally {
            close();
        }
    }
}
