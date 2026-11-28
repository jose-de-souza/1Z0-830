// expect: output
// > open-a close-a catch finally
public class Q05 {
    static class Res implements AutoCloseable {
        private final String name;

        Res(String name) {
            if (name.isEmpty()) {
                throw new IllegalArgumentException("no name");
            }
            this.name = name;
            System.out.print("open-" + name + " ");
        }

        @Override
        public void close() {
            System.out.print("close-" + name + " ");
        }
    }

    public static void main(String[] args) {
        try (Res a = new Res("a"); Res b = new Res(""); Res c = new Res("c")) {
            System.out.print("body " + a + b + c);
        } catch (IllegalArgumentException problem) {
            System.out.print("catch ");
        } finally {
            System.out.println("finally");
        }
    }
}
