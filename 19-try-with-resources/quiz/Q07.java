// expect: output
// > bodyfalse1 close0
public class Q07 {
    static class Res implements AutoCloseable {
        @Override
        public void close() {
            throw new IllegalStateException("close");
        }
    }

    static String describe(RuntimeException problem) {
        return problem.getMessage() + problem.getSuppressed().length;
    }

    static String modern() {
        try (Res res = new Res()) {
            throw new IllegalArgumentException("body" + (res == null));
        } catch (RuntimeException problem) {
            return describe(problem);
        }
    }

    static String classic() {
        Res res = new Res();
        try {
            try {
                throw new IllegalArgumentException("body" + (res == null));
            } finally {
                res.close();
            }
        } catch (RuntimeException problem) {
            return describe(problem);
        }
    }

    public static void main(String[] args) {
        System.out.println(modern() + " " + classic());
    }
}
