// expect: output
// > 3 5 3 8 6
public class Q05 {
    interface Limits {
        int MAX = 3;

        static int twice() {
            return MAX * 2;
        }

        default int max() {
            return MAX;
        }
    }

    static class Shelf implements Limits {
        int MAX = 5;

        @Override
        public int max() {
            return MAX + Limits.MAX;
        }
    }

    public static void main(String[] args) {
        Shelf shelf = new Shelf();
        Limits limits = shelf;
        System.out.println(Limits.MAX + " " + shelf.MAX + " " + limits.MAX + " " + limits.max() + " " + Limits.twice());
    }
}
