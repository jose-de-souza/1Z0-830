// expect: does not compile
// message: cannot find symbol
// message: method max()
public class Trap05 {
    interface Limits {
        static int max() {
            return 10;
        }
    }

    static class Shelf implements Limits {
    }

    public static void main(String[] args) {
        System.out.println(Shelf.max());
    }
}
