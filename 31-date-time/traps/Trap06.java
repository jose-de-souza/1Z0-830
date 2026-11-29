// expect: throws java.time.temporal.UnsupportedTemporalTypeException
import java.time.LocalTime;
import java.time.Period;

public class Trap06 {
    public static void main(String[] args) {
        LocalTime time = LocalTime.of(9, 0);
        System.out.println(time.plus(Period.ofDays(1)));
    }
}
