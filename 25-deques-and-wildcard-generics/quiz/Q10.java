// expect: output
// > 30 20 Pallet b
import java.util.List;

public class Q10 {
    static class Crate implements Comparable<Crate> {
        final int weight;

        Crate(int weight) {
            this.weight = weight;
        }

        @Override
        public int compareTo(Crate other) {
            return Integer.compare(weight, other.weight);
        }
    }

    static class Pallet extends Crate {
        Pallet(int weight) {
            super(weight * 10);
        }
    }

    static <T extends Comparable<? super T>> T top(List<? extends T> items) {
        T best = items.get(0);
        for (T item : items) {
            if (item.compareTo(best) >= 0) {
                best = item;
            }
        }
        return best;
    }

    public static void main(String[] args) {
        List<Pallet> pallets = List.of(new Pallet(3), new Pallet(1));
        List<Crate> crates = List.of(new Crate(20), new Pallet(2), new Crate(5));
        Pallet pallet = top(pallets);
        Crate crate = top(crates);
        System.out.println(pallet.weight + " " + crate.weight + " " + crate.getClass().getSimpleName() + " "
                + top(List.of("b", "a")));
    }
}
