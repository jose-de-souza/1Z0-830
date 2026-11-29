// expect: output
// > 05/06/2026 00:00
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class Trap02Fixed {
    public static void main(String[] args) {
        LocalDate date = LocalDate.of(2026, 6, 5);
        System.out.println(date.atStartOfDay().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")));
    }
}
