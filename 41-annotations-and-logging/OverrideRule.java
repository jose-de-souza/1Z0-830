import java.util.List;

public class OverrideRule {
    static class Loose {
        final String code;

        Loose(String code) {
            this.code = code;
        }

        // An overload: Object.equals takes an Object. No @Override, so nothing warns.
        public boolean equals(Loose other) {
            return other != null && code.equals(other.code);
        }
    }

    static class Strict {
        final String code;

        Strict(String code) {
            this.code = code;
        }

        @Override
        public boolean equals(Object other) {
            return other instanceof Strict strict && code.equals(strict.code);
        }

        @Override
        public int hashCode() {
            return code.hashCode();
        }

        @Override
        public String toString() {
            return "Strict " + code;
        }
    }

    public static void main(String[] args) {
        System.out.println(new Loose("KB").equals(new Loose("KB")));
        System.out.println(List.of(new Loose("KB")).contains(new Loose("KB")));
        System.out.println(List.of(new Strict("KB")).contains(new Strict("KB")));
        System.out.println(new Strict("KB"));
    }
}
