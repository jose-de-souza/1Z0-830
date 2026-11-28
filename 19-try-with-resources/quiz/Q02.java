// expect: output
// > body truetrue: Z Y X
public class Q02 {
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
        try (Res x = new Res("X"); Res y = new Res("Y"); Res z = new Res("Z")) {
            throw new RuntimeException("body " + (x != y) + (y != z));
        } catch (RuntimeException problem) {
            System.out.print(problem.getMessage() + ":");
            for (Throwable suppressed : problem.getSuppressed()) {
                System.out.print(" " + suppressed.getMessage());
            }
            System.out.println();
        }
    }
}
