// objective: Handling Exceptions
// key: B
// expect: output
// > +a-a open b 0 end
public class Q16 {
    static class Resource implements AutoCloseable {
        private final String name;

        Resource(String name, boolean fail) {
            if (fail) {
                throw new IllegalStateException("open " + name);
            }
            this.name = name;
            System.out.print("+" + name);
        }

        @Override
        public void close() {
            System.out.print("-" + name);
        }
    }

    public static void main(String[] args) {
        try (Resource a = new Resource("a", false);
             Resource b = new Resource("b", true);
             Resource c = new Resource("c", false)) {
            System.out.print(" body");
        } catch (IllegalStateException e) {
            System.out.print(" " + e.getMessage() + " " + e.getSuppressed().length);
        } finally {
            System.out.println(" end");
        }
    }
}
