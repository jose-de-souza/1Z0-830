// expect: output
// > PT1H30M PT1H1M1S PT48H PT-15H-30M 2 06:30
import java.time.Duration;
import java.time.LocalTime;

public class Q05 {
    public static void main(String[] args) {
        Duration shift = Duration.between(LocalTime.of(22, 0), LocalTime.of(6, 30));
        System.out.println(Duration.ofMinutes(90) + " " + Duration.ofSeconds(3661) + " " + Duration.ofDays(2) + " "
                + shift + " " + Duration.ofMinutes(150).toHours() + " " + LocalTime.of(22, 0).plusHours(8).plusMinutes(30));
    }
}
