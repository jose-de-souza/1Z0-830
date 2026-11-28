// expect: does not compile
// message: case high ->
// message: case mid ->
// message: constant expression required
// message: 2 errors
public class Q07 {
    public static void main(String[] args) {
        final int low = 1;
        int high = 2;
        final int mid;
        mid = 5;
        int x = 1;
        switch (x) {
            case low -> System.out.println("low");
            case high -> System.out.println("high");
            case mid -> System.out.println("mid");
            case 3 + 4 -> System.out.println("seven");
            case 'a' -> System.out.println("a");
            default -> System.out.println("other");
        }
    }
}
