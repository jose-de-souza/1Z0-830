// expect: output
// > true false close finally end
public class Q06 {
    static class Res implements AutoCloseable {
        @Override
        public void close() {
            System.out.print("close ");
        }
    }

    static Res find(boolean present) {
        return present ? new Res() : null;
    }

    public static void main(String[] args) {
        try (Res first = find(false); Res second = find(true)) {
            System.out.print((first == null) + " " + (second == null) + " ");
        } finally {
            System.out.print("finally ");
        }
        System.out.println("end");
    }
}
