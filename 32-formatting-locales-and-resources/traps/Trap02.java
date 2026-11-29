// expect: throws java.time.temporal.UnsupportedTemporalTypeException
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class Trap02 {
    public static void main(String[] args) {
        LocalDate date = LocalDate.of(2026, 6, 5);
        System.out.println(date.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")));
    }
}
