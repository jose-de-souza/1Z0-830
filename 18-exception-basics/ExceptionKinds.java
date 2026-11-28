import java.io.FileNotFoundException;
import java.io.IOException;

/** Sorts exceptions into checked and unchecked, and shows who throws the common ones. */
public class ExceptionKinds {
    static String kind(Throwable problem) {
        return problem instanceof RuntimeException || problem instanceof Error ? "unchecked" : "checked";
    }

    public static void main(String[] args) {
        Throwable[] samples = {
            new Exception("plain"),
            new IOException("disk"),
            new FileNotFoundException("orders.csv"),
            new RuntimeException("plain"),
            new IllegalArgumentException("quantity"),
            new NumberFormatException("x"),
            new StackOverflowError()
        };
        for (Throwable sample : samples) {
            System.out.println(sample.getClass().getSimpleName() + ": " + kind(sample)
                    + ", extends " + sample.getClass().getSuperclass().getSimpleName());
        }

        int[] slots = new int[2];
        String missing = null;
        Object text = "five";
        int zero = 0;
        for (int attempt = 1; attempt <= 6; attempt++) {
            try {
                switch (attempt) {
                    case 1 -> slots[2] = 1;
                    case 2 -> System.out.println(missing.length());
                    case 3 -> System.out.println((Integer) text);
                    case 4 -> System.out.println(10 / zero);
                    case 5 -> System.out.println(Integer.parseInt("12a"));
                    default -> System.out.println("abc".charAt(3));
                }
            } catch (RuntimeException problem) {
                System.out.println(attempt + " " + problem.getClass().getSimpleName());
            }
        }
    }
}
