// expect: output
// > unknown
import java.util.Optional;

public class Trap02Fixed {
    static String lookup(String sku) {
        return sku.startsWith("KB") ? "keyboard" : null;
    }

    public static void main(String[] args) {
        Optional<String> name = Optional.ofNullable(lookup("MS-10"));
        System.out.println(name.orElse("unknown"));
    }
}
