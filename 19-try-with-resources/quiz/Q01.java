// expect: output
// > AB1ba345
public class Q01 {
    static class Res implements AutoCloseable {
        private final String name;

        Res(String name) {
            this.name = name;
            System.out.print(name);
        }

        @Override
        public void close() {
            System.out.print(name.toLowerCase());
        }
    }

    public static void main(String[] args) {
        try (Res a = new Res("A"); Res b = new Res("B")) {
            System.out.print("1");
            if (a != b) {
                throw new IllegalStateException();
            }
            System.out.print("2");
        } catch (IllegalStateException problem) {
            System.out.print("3");
        } finally {
            System.out.print("4");
        }
        System.out.println("5");
    }
}
