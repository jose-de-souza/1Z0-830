/** Represents one order while exposing class and object initialization order. */
public final class PurchaseOrder {
    public static final String CHANNEL_CODE = "WEB";
    private static final String DEFAULT_STATUS = loadDefaultStatus();
    private static int createdCount;

    private final String orderNumber = OrderNumberSequence.nextOrderNumber(CHANNEL_CODE);
    private final StringBuilder initializationTrace = new StringBuilder("field");

    {
        initializationTrace.append(" -> initializer");
    }

    private final String customerName;
    private final String status;

    public PurchaseOrder(String customerName) {
        this.customerName = customerName;
        status = DEFAULT_STATUS;
        createdCount++;
        initializationTrace.append(" -> constructor");
    }

    private static String loadDefaultStatus() {
        System.out.println("PurchaseOrder class initialized");
        return "NEW";
    }

    public String summary() {
        return orderNumber + " for " + customerName + " [" + status + "]";
    }

    public String initializationTrace() {
        return initializationTrace.toString();
    }

    public static int createdCount() {
        return createdCount;
    }
}