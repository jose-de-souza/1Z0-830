// expect: output
// > done
import java.util.concurrent.Callable;

public class Trap09Fixed {
    public static void main(String[] args) throws Exception {
        Callable<String> pause = () -> {
            Thread.sleep(10);
            return "done";
        };
        System.out.println(pause.call());
    }
}
