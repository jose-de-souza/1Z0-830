// expect: output
// > 2026-07-04 07:00 2026-07-04T07:00:05 74 2026-07-04T00:00
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.Month;

public class Q01 {
    public static void main(String[] args) {
        LocalDate date = LocalDate.of(2026, Month.JULY, 4);
        LocalTime time = LocalTime.of(7, 0, 0);
        LocalDateTime dateTime = LocalDateTime.of(date, time.plusSeconds(5));
        System.out.println(date + " " + time + " " + dateTime + " " + date.getMonthValue() + date.getDayOfMonth()
                + " " + date.atStartOfDay());
    }
}
