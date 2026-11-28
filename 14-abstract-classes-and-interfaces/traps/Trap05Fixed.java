// expect: output
// > 10
public class Trap05Fixed {
    interface Limits {
        static int max() {
            return 10;
        }
    }

    static class Shelf implements Limits {
    }

    public static void main(String[] args) {
        System.out.println(Limits.max());
    }
}
