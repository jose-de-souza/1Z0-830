// objective: Handling Exceptions
// key: B
// expect: output
// > TBAXBAF
public class Q15 {
    static class Door implements AutoCloseable {
        private final String name;

        Door(String name) {
            this.name = name;
        }

        @Override
        public void close() {
            System.out.print(name);
            throw new IllegalStateException(name);
        }
    }

    public static void main(String[] args) {
        try (Door a = new Door("A"); Door b = new Door("B")) {
            System.out.print("T");
            throw new RuntimeException("X");
        } catch (RuntimeException e) {
            System.out.print(e.getMessage());
            for (Throwable suppressed : e.getSuppressed()) {
                System.out.print(suppressed.getMessage());
            }
        } finally {
            System.out.println("F");
        }
    }
}
