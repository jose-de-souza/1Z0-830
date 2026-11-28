// expect: throws java.lang.NullPointerException
import java.util.Optional;

public class Trap02 {
    static String lookup(String sku) {
        return sku.startsWith("KB") ? "keyboard" : null;
    }

    public static void main(String[] args) {
        Optional<String> name = Optional.of(lookup("MS-10"));
        System.out.println(name.orElse("unknown"));
    }
}
