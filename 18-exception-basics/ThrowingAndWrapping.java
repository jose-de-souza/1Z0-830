import java.io.IOException;

/** Declares two exception classes of its own, wraps a cause, and throws an exception again. */
public class ThrowingAndWrapping {
    static class OutOfStockException extends Exception {
        private static final long serialVersionUID = 1L;
        private final int missing;

        OutOfStockException(String product, int missing) {
            super(product + " is short by " + missing);
            this.missing = missing;
        }

        int missing() {
            return missing;
        }
    }

    static class OrderRejectedException extends RuntimeException {
        private static final long serialVersionUID = 1L;

        OrderRejectedException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    static void reserve(String product, int wanted, int inStock) throws OutOfStockException {
        if (wanted > inStock) {
            throw new OutOfStockException(product, wanted - inStock);
        }
        System.out.println("reserved " + wanted + " " + product);
    }

    static void order(String product, int wanted) {
        try {
            reserve(product, wanted, 3);
        } catch (OutOfStockException problem) {
            throw new OrderRejectedException("order rejected", problem);
        }
    }

    static void send(boolean online) throws IOException {
        try {
            if (!online) {
                throw new IOException("offline");
            }
            System.out.println("sent");
        } catch (Exception problem) {
            System.out.println("logging: " + problem.getMessage());
            throw problem;
        }
    }

    public static void main(String[] args) {
        try {
            reserve("keyboard", 2, 3);
            reserve("mouse", 5, 3);
        } catch (OutOfStockException problem) {
            System.out.println(problem.getMessage() + " (" + problem.missing() + ")");
        }

        try {
            order("monitor", 4);
        } catch (OrderRejectedException problem) {
            System.out.println(problem.getMessage() + ", cause: " + problem.getCause().getMessage());
        }

        try {
            send(true);
            send(false);
        } catch (IOException problem) {
            System.out.println("caller got " + problem.getClass().getSimpleName());
        }

        Exception plain = new Exception();
        System.out.println(plain.getMessage() + " / " + plain.getCause() + " / " + new IOException("disk"));
    }
}
