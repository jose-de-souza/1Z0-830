/** Parses order requests and supplies overloads selected by target types. */
public final class OrderRequestParser {
    private OrderRequestParser() {
    }

    public static OrderRequest parse(String row) {
        String[] fields = row.split(":");
        return new OrderRequest(fields[0], Integer.parseInt(fields[1]));
    }

    public static OrderRequest parse(String orderId, int quantity) {
        return new OrderRequest(orderId, quantity);
    }
}