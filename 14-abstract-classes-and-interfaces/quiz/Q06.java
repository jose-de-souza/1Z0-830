// expect: does not compile
// message: int b = Shelf.twice();
// message: int c = shelf.twice();
// message: Limits.MAX = 4;
// message: 3 errors
public class Q06 {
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
    }

    public static void main(String[] args) {
        Shelf shelf = new Shelf();
        int a = Limits.twice();
        int b = Shelf.twice();
        int c = shelf.twice();
        int d = shelf.max();
        int e = Shelf.MAX;
        Limits.MAX = 4;
        System.out.println(a + b + c + d + e);
    }
}
