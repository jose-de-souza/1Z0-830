// objective: Handling Exceptions
// key: A
// expect: output
// > body ba close b 1 close a
public class Q47 {
    static class Resource implements AutoCloseable {
        private final String name;

        Resource(String name) {
            this.name = name;
        }

        @Override
        public void close() {
            System.out.print(name);
            throw new IllegalStateException("close " + name);
        }
    }

    public static void main(String[] args) {
        Resource a = new Resource("a");
        Resource b = new Resource("b");
        try (a; b) {
            System.out.print("body ");
        } catch (IllegalStateException e) {
            System.out.println(" " + e.getMessage() + " " + e.getSuppressed().length + " " + e.getSuppressed()[0].getMessage());
        }
    }
}
