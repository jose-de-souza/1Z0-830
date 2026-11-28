/** Shows which exception the caller receives when the body and close() both fail. */
public class SuppressedFailures {
    static class Flaky implements AutoCloseable {
        private final String name;

        Flaky(String name) {
            this.name = name;
        }

        void use() {
            System.out.println("use " + name);
        }

        @Override
        public void close() {
            System.out.println("close " + name);
            throw new IllegalStateException("close " + name + " failed");
        }
    }

    static void report(String label, Exception problem) {
        System.out.println(label + ": " + problem.getMessage());
        for (Throwable suppressed : problem.getSuppressed()) {
            System.out.println("  suppressed: " + suppressed.getMessage());
        }
    }

    public static void main(String[] args) {
        try (Flaky first = new Flaky("first"); Flaky second = new Flaky("second")) {
            first.use();
            second.use();
            throw new IllegalArgumentException("body failed");
        } catch (RuntimeException problem) {
            report("body and both closes fail", problem);
        }

        try (Flaky first = new Flaky("first"); Flaky second = new Flaky("second")) {
            first.use();
            second.use();
        } catch (RuntimeException problem) {
            report("only the closes fail", problem);
        }

        Flaky manual = new Flaky("manual");
        try {
            try {
                manual.use();
                throw new IllegalArgumentException("body failed");
            } finally {
                manual.close();
            }
        } catch (RuntimeException problem) {
            report("closed in finally", problem);
        }
    }
}
