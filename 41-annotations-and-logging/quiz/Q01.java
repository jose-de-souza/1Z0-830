// expect: output
// > true false false 1
import java.util.ArrayList;
import java.util.List;

public class Q01 {
    static class Sku {
        final String code;

        Sku(String code) {
            this.code = code;
        }

        public boolean equals(Sku other) {
            return other != null && code.equals(other.code);
        }

        public int hashCode() {
            return code.hashCode();
        }
    }

    public static void main(String[] args) {
        Sku first = new Sku("KB");
        Sku second = new Sku("KB");
        Object third = second;
        List<Sku> list = new ArrayList<>(List.of(first));
        list.remove(second);
        System.out.println(first.equals(second) + " " + first.equals(third) + " " + list.contains(second) + " "
                + list.size());
    }
}
