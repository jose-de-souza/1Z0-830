/** Writes out by hand what a try-with-resources statement does, and compares the two. */
public class WrittenByHand {
    static class Flaky implements AutoCloseable {
        @Override
        public void close() {
            throw new IllegalStateException("close failed");
        }
    }

    static void automatic(boolean bodyFails) {
        try (Flaky flaky = new Flaky()) {
            work(flaky, bodyFails);
        }
    }

    static void byHand(boolean bodyFails) {
        Flaky flaky = new Flaky();
        Throwable primary = null;
        try {
            work(flaky, bodyFails);
        } catch (Throwable problem) {
            primary = problem;
            throw problem;
        } finally {
            if (flaky != null) {
                if (primary != null) {
                    try {
                        flaky.close();
                    } catch (Throwable fromClose) {
                        primary.addSuppressed(fromClose);
                    }
                } else {
                    flaky.close();
                }
            }
        }
    }

    static void work(Flaky flaky, boolean fails) {
        if (fails) {
            throw new IllegalArgumentException("body failed with " + flaky.getClass().getSimpleName());
        }
    }

    static String describe(boolean written, boolean bodyFails) {
        try {
            if (written) {
                byHand(bodyFails);
            } else {
                automatic(bodyFails);
            }
            return "no exception";
        } catch (RuntimeException problem) {
            return problem.getMessage() + ", suppressed: " + problem.getSuppressed().length;
        }
    }

    public static void main(String[] args) {
        System.out.println("automatic: " + describe(false, true));
        System.out.println("by hand:   " + describe(true, true));
        System.out.println("automatic: " + describe(false, false));
        System.out.println("by hand:   " + describe(true, false));
    }
}
