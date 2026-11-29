import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.FormatStyle;
import java.util.Locale;

/** Formats and parses dates and times with predefined, localised and pattern formatters. */
public class DateFormats {
    static String ascii(String text) {
        return text.replace(' ', '~').replace(' ', '~');
    }

    public static void main(String[] args) {
        LocalDate date = LocalDate.of(2026, 6, 5);
        LocalTime time = LocalTime.of(14, 7, 9);
        LocalDateTime dateTime = LocalDateTime.of(date, time);

        System.out.println(date.format(DateTimeFormatter.ISO_LOCAL_DATE) + " "
                + DateTimeFormatter.ISO_LOCAL_TIME.format(time) + " "
                + dateTime.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));

        for (Locale locale : new Locale[] {Locale.US, Locale.GERMANY, Locale.FRANCE}) {
            System.out.println(locale + ": "
                    + ascii(date.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.SHORT).withLocale(locale)))
                    + " | "
                    + ascii(date.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(locale)))
                    + " | "
                    + ascii(date.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.LONG).withLocale(locale)))
                    + " | "
                    + ascii(time.format(DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT).withLocale(locale))));
        }

        String[] patterns = {"yyyy-MM-dd", "d/M/yy", "dd MMM yyyy", "MMMM d, yyyy", "EEE, EEEE", "HH:mm:ss",
            "h:mm a", "hh 'o''clock'", "yyyy-MM-dd'T'HH:mm"};
        StringBuilder line = new StringBuilder();
        for (String pattern : patterns) {
            line.append('[').append(ascii(dateTime.format(DateTimeFormatter.ofPattern(pattern, Locale.US))))
                    .append("] ");
        }
        System.out.println(line.toString().strip());

        DateTimeFormatter european = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        LocalDate parsed = LocalDate.parse("05/06/2026", european);
        LocalTime parsedTime = LocalTime.parse("14:07", DateTimeFormatter.ofPattern("HH:mm"));
        System.out.println(parsed + " " + parsed.equals(date) + " " + parsedTime);

        try {
            date.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
        } catch (DateTimeException problem) {
            System.out.println("a date has no hour: " + problem.getClass().getSimpleName());
        }
        try {
            LocalDate.parse("5/6/2026", european);
        } catch (DateTimeParseException problem) {
            System.out.println("dd needs two digits: " + problem.getClass().getSimpleName());
        }
        try {
            dateTime.format(DateTimeFormatter.ofLocalizedTime(FormatStyle.LONG).withLocale(Locale.US));
        } catch (DateTimeException problem) {
            System.out.println("LONG time needs a zone: " + problem.getClass().getSimpleName());
        }
    }
}
