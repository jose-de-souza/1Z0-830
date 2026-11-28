// expect: output
// > false
import java.util.HashSet;
import java.util.Set;

public class Trap02 {
    static class Sku {
        final String code;

        Sku(String code) {
            this.code = code;
        }

        @Override
        public boolean equals(Object other) {
            return other instanceof Sku sku && code.equals(sku.code);
        }
    }

    public static void main(String[] args) {
        Set<Sku> seen = new HashSet<>();
        seen.add(new Sku("KB-21"));
        System.out.println(seen.contains(new Sku("KB-21")));
    }
}
