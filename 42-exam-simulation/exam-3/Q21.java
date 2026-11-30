// objective: Handling Exceptions
// key: C
// expect: output
// > ok5 S:negative I:empty 3
public class Q21 {
    static class StockException extends Exception {
        StockException(String message) {
            super(message);
        }
    }

    static int calls = 0;

    static int check(int stock) throws StockException {
        if (stock < 0) {
            throw new StockException("negative");
        }
        if (stock == 0) {
            throw new IllegalStateException("empty");
        }
        return stock;
    }

    static String run(int stock) {
        try {
            return "ok" + check(stock);
        } catch (StockException | IllegalStateException e) {
            return e.getClass().getSimpleName().charAt(0) + ":" + e.getMessage();
        } finally {
            calls++;
        }
    }

    public static void main(String[] args) {
        System.out.println(run(5) + " " + run(-1) + " " + run(0) + " " + calls);
    }
}
