// expect: output
// > 09:00
import java.time.Duration;
import java.time.LocalTime;

public class Trap06Fixed {
    public static void main(String[] args) {
        LocalTime time = LocalTime.of(9, 0);
        System.out.println(time.plus(Duration.ofHours(24)));
    }
}
