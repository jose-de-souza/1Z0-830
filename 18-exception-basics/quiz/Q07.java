// expect: output
// > reserved rejected / only 3 left / false
public class Q07 {
    static class StockException extends Exception {
        StockException(String message) {
            super(message);
        }
    }

    static class OrderException extends RuntimeException {
        OrderException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    static void reserve(int quantity) throws StockException {
        if (quantity > 3) {
            throw new StockException("only 3 left");
        }
    }

    static void order(int quantity) {
        try {
            reserve(quantity);
            System.out.print("reserved ");
        } catch (StockException problem) {
            throw new OrderException("rejected", problem);
        }
    }

    public static void main(String[] args) {
        try {
            order(2);
            order(5);
            order(1);
        } catch (OrderException problem) {
            System.out.println(problem.getMessage() + " / " + problem.getCause().getMessage()
                    + " / " + (problem.getCause() instanceof RuntimeException));
        }
    }
}
