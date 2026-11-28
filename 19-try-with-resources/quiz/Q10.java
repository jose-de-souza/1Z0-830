// expect: output
// > true true false false true false
public class Q10 {
    static class Door implements AutoCloseable {
        boolean open = true;

        @Override
        public void close() {
            open = false;
        }
    }

    public static void main(String[] args) {
        Door outer = new Door();
        Door seen = null;
        try (outer; Door inner = new Door()) {
            seen = inner;
            System.out.print(outer.open + " " + inner.open + " ");
            throw new IllegalStateException("stop");
        } catch (IllegalStateException problem) {
            System.out.print(outer.open + " " + seen.open + " ");
        } finally {
            outer.open = true;
        }
        System.out.println(outer.open + " " + seen.open);
    }
}
