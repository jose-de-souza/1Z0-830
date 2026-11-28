import java.time.DateTimeException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.Month;

/** Creates dates and times without a time zone and reads their parts. */
public class LocalTypes {
    public static void main(String[] args) {
        LocalDate date = LocalDate.of(2026, 3, 5);
        LocalDate sameDate = LocalDate.of(2026, Month.MARCH, 5);
        LocalDate parsedDate = LocalDate.parse("2026-03-05");
        System.out.println(date + " " + date.equals(sameDate) + " " + date.equals(parsedDate));

        LocalTime time = LocalTime.of(9, 5);
        LocalTime withSeconds = LocalTime.of(9, 5, 30);
        LocalTime zeroSeconds = LocalTime.of(9, 5, 0);
        System.out.println(time + " " + withSeconds + " " + zeroSeconds + " " + LocalTime.parse("18:30") + " "
                + LocalTime.MIDNIGHT + " " + LocalTime.NOON);

        LocalDateTime dateTime = LocalDateTime.of(2026, 3, 5, 9, 5);
        LocalDateTime combined = LocalDateTime.of(date, time);
        LocalDateTime fromDate = date.atTime(9, 5);
        LocalDateTime startOfDay = date.atStartOfDay();
        System.out.println(dateTime + " " + dateTime.equals(combined) + " " + dateTime.equals(fromDate) + " "
                + startOfDay);

        System.out.println(date.getYear() + " " + date.getMonth() + " " + date.getMonthValue() + " "
                + date.getDayOfMonth() + " " + date.getDayOfWeek() + " " + date.getDayOfYear() + " "
                + date.lengthOfMonth() + " " + date.isLeapYear());
        System.out.println(dateTime.toLocalDate() + " " + dateTime.toLocalTime() + " " + time.getHour() + " "
                + time.getMinute() + " " + (date.getDayOfWeek() == DayOfWeek.THURSDAY) + " "
                + Month.MARCH.plus(11) + " " + DayOfWeek.SUNDAY.plus(1));

        try {
            LocalDate.of(2026, 2, 29);
        } catch (DateTimeException problem) {
            System.out.println(problem.getMessage());
        }
        try {
            LocalTime.of(24, 0);
        } catch (DateTimeException problem) {
            System.out.println(problem.getMessage());
        }
    }
}
