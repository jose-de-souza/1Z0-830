// expect: output
// > packed
// > closed
public class Trap04Fixed {
    static class Box implements AutoCloseable {
        void pack() {
            System.out.println("packed");
        }

        @Override
        public void close() {
            System.out.println("closed");
        }
    }

    public static void main(String[] args) {
        try (Box box = new Box()) {
            box.pack();
        }
    }
}
