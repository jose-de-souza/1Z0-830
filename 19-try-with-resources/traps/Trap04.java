// expect: does not compile
// message: unreported exception Exception; must be caught or declared to be thrown
// message: exception thrown from implicit call to close() on resource variable 'box'
public class Trap04 {
    static class Box implements AutoCloseable {
        void pack() {
            System.out.println("packed");
        }

        @Override
        public void close() throws Exception {
            System.out.println("closed");
        }
    }

    public static void main(String[] args) {
        try (Box box = new Box()) {
            box.pack();
        }
    }
}
