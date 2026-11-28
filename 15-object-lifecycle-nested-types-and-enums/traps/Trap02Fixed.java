// expect: output
// > true
import java.util.HashSet;
import java.util.Set;

public class Trap02Fixed {
    static class Sku {
        final String code;

        Sku(String code) {
            this.code = code;
        }

        @Override
        public boolean equals(Object other) {
            return other instanceof Sku sku && code.equals(sku.code);
        }

        @Override
        public int hashCode() {
            return code.hashCode();
        }
    }

    public static void main(String[] args) {
        Set<Sku> seen = new HashSet<>();
        seen.add(new Sku("KB-21"));
        System.out.println(seen.contains(new Sku("KB-21")));
    }
}
