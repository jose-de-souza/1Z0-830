// expect: output
// > body true Y 1 X
public class Q04 {
    static class Res implements AutoCloseable {
        private final String name;

        Res(String name) {
            this.name = name;
        }

        @Override
        public void close() {
            throw new IllegalStateException(name);
        }
    }

    public static void main(String[] args) {
        try (Res x = new Res("X"); Res y = new Res("Y")) {
            System.out.print("body " + (x != y) + " ");
        } catch (IllegalStateException problem) {
            System.out.println(problem.getMessage() + " " + problem.getSuppressed().length + " "
                    + problem.getSuppressed()[0].getMessage());
        }
    }
}
