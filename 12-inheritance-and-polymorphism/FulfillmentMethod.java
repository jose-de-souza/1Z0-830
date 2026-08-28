/** Defines state and behavior shared by concrete order-fulfillment methods. */
public class FulfillmentMethod {
    private final String orderId;
    private final StringBuilder constructionTrace = new StringBuilder("FulfillmentMethod");

    public FulfillmentMethod(String orderId) {
        if (orderId == null || orderId.isBlank()) {
            throw new IllegalArgumentException("order id must not be blank");
        }
        this.orderId = orderId;
    }

    protected final String orderId() {
        return orderId;
    }

    protected final void recordConstruction(String typeName) {
        constructionTrace.append(" -> ").append(typeName);
    }

    public String route() {
        return "distribution center";
    }

    public long feeCents() {
        return 0;
    }

    public String summary() {
        return orderId + " | " + route() + " | fee " + feeCents() + " cents";
    }

    public String constructionTrace() {
        return constructionTrace.toString();
    }

    public static String channel() {
        return "general fulfillment";
    }
}