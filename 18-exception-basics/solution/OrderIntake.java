// expect: output
// > checked keyboard
// > accepted 2 keyboard
// > checked mouse
// > waiting list: mouse is short by 3 (3)
// > checked monitor
// > invalid: quantity is not a number, cause NumberFormatException
// > checked cable
// > invalid: quantity must be positive: 0
// > checked dock
// > not handled by accept: NullPointerException
public class OrderIntake {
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

    static class InvalidOrderException extends RuntimeException {
        private static final long serialVersionUID = 1L;

        InvalidOrderException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    static int parseQuantity(String text) {
        try {
            int quantity = Integer.parseInt(text.strip());
            if (quantity <= 0) {
                throw new InvalidOrderException("quantity must be positive: " + quantity, null);
            }
            return quantity;
        } catch (NumberFormatException problem) {
            throw new InvalidOrderException("quantity is not a number", problem);
        }
    }

    static void reserve(String product, int quantity, int inStock) throws OutOfStockException {
        if (quantity > inStock) {
            throw new OutOfStockException(product, quantity - inStock);
        }
    }

    static String accept(String product, String quantityText) {
        try {
            int quantity = parseQuantity(quantityText);
            reserve(product, quantity, 5);
            return "accepted " + quantity + " " + product;
        } catch (OutOfStockException problem) {
            return "waiting list: " + problem.getMessage() + " (" + problem.missing() + ")";
        } catch (InvalidOrderException problem) {
            Throwable cause = problem.getCause();
            return "invalid: " + problem.getMessage()
                    + (cause == null ? "" : ", cause " + cause.getClass().getSimpleName());
        } finally {
            System.out.println("checked " + product);
        }
    }

    public static void main(String[] args) {
        System.out.println(accept("keyboard", " 2 "));
        System.out.println(accept("mouse", "8"));
        System.out.println(accept("monitor", "two"));
        System.out.println(accept("cable", "0"));
        try {
            System.out.println(accept("dock", null));
        } catch (RuntimeException problem) {
            System.out.println("not handled by accept: " + problem.getClass().getSimpleName());
        }
    }
}
