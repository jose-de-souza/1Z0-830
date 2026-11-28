import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/** Changes an object after it was put into a HashSet. */
public class MutableElements {
    static class Sku {
        String code;

        Sku(String code) {
            this.code = code;
        }

        @Override
        public boolean equals(Object other) {
            return other instanceof Sku sku && code.equals(sku.code);
        }

        @Override
        public int hashCode() {
            return Objects.hash(code);
        }

        @Override
        public String toString() {
            return code;
        }
    }

    public static void main(String[] args) {
        Sku sku = new Sku("KB-21");
        Set<Sku> shelf = new HashSet<>();
        shelf.add(sku);
        System.out.println(shelf.contains(sku) + " " + shelf.contains(new Sku("KB-21")));

        sku.code = "KB-22";
        System.out.println(shelf + " " + shelf.size());
        System.out.println(shelf.contains(sku) + " " + shelf.contains(new Sku("KB-22")) + " "
                + shelf.contains(new Sku("KB-21")) + " " + shelf.remove(sku));

        System.out.println(shelf.add(sku) + " " + shelf + " " + shelf.size());
    }
}
