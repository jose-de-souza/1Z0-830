// expect: output
// > 03/02/26 | 2/3/2026 | Feb 3 | 04:05 PM | 16:5:9 | 2026y Tuesday
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class Q06 {
    public static void main(String[] args) {
        LocalDateTime moment = LocalDateTime.of(2026, 2, 3, 16, 5, 9);
        String[] patterns = {"dd/MM/yy", "M/d/yyyy", "MMM d", "hh:mm a", "H:m:s", "yyyy'y' EEEE"};
        StringBuilder line = new StringBuilder();
        for (String pattern : patterns) {
            line.append(moment.format(DateTimeFormatter.ofPattern(pattern, Locale.US))).append(" | ");
        }
        System.out.println(line.substring(0, line.length() - 3));
    }
}
