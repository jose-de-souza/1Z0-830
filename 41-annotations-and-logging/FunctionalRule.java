import java.util.Comparator;

public class FunctionalRule {
    @FunctionalInterface
    interface Discount {
        int apply(int cents);

        default Discount then(Discount next) {
            return cents -> next.apply(apply(cents));
        }

        static Discount none() {
            return cents -> cents;
        }

        // Declared by Object too, so it does not count as a second abstract method.
        @Override
        String toString();
    }

    public static void main(String[] args) {
        Discount tenPercent = cents -> cents - cents / 10;
        Discount oneEuro = cents -> cents - 100;
        System.out.println(tenPercent.then(oneEuro).apply(2000));
        System.out.println(Discount.none().apply(2000));

        System.out.println(Discount.class.isAnnotationPresent(FunctionalInterface.class));
        // Comparator carries the annotation; Comparable is functional without it.
        System.out.println(Comparator.class.isAnnotationPresent(FunctionalInterface.class) + " "
                + Comparable.class.isAnnotationPresent(FunctionalInterface.class));
        Comparable<String> byLength = other -> 3 - other.length();
        System.out.println(byLength.compareTo("KB"));
    }
}
