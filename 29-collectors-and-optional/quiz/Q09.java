// expect: output
// > x NPE NSEE false NSEE null
import java.util.NoSuchElementException;
import java.util.Optional;

public class Q09 {
    public static void main(String[] args) {
        String missing = null;
        for (int attempt = 1; attempt <= 6; attempt++) {
            try {
                Object result = switch (attempt) {
                    case 1 -> Optional.ofNullable(missing).orElse("x");
                    case 2 -> Optional.of(missing).orElse("x");
                    case 3 -> Optional.ofNullable(missing).get();
                    case 4 -> Optional.of("kb").map(text -> missing).isPresent();
                    case 5 -> Optional.empty().orElseThrow();
                    default -> Optional.ofNullable(missing).orElse(null);
                };
                System.out.print(result + " ");
            } catch (NullPointerException problem) {
                System.out.print("NPE ");
            } catch (NoSuchElementException problem) {
                System.out.print("NSEE ");
            }
        }
        System.out.println();
    }
}
