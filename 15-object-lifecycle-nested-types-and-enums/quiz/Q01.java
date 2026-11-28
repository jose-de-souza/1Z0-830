// expect: output
// > false true true true false Sku:kb true
public class Q01 {
    static final class Sku {
        final String code;

        Sku(String code) {
            this.code = code;
        }

        @Override
        public boolean equals(Object other) {
            return other instanceof Sku sku && code.equalsIgnoreCase(sku.code);
        }

        @Override
        public int hashCode() {
            return code.toLowerCase().hashCode();
        }

        @Override
        public String toString() {
            return "Sku:" + code;
        }
    }

    public static void main(String[] args) {
        Sku a = new Sku("kb");
        Sku b = new Sku("KB");
        Sku c = a;
        Object o = b;
        System.out.println((a == b) + " " + a.equals(b) + " " + a.equals(o) + " "
                + (a.hashCode() == b.hashCode()) + " " + a.equals("kb") + " " + a + " " + (a == c));
    }
}
