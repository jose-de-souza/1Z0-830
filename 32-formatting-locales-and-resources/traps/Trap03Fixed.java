// expect: output
// > 2026-06-05
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Trap03Fixed {
    public static void main(String[] args) {
        LocalDateTime shipped = LocalDateTime.of(2026, 6, 5, 14, 7);
        System.out.println(shipped.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
    }
}
