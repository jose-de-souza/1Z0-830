import java.io.IOException;
import java.io.InvalidObjectException;
import java.io.ObjectInputStream;
import java.io.Serializable;

/** Serializable order state with validated and transient fields. */
public final class OrderSnapshot extends WarehouseContext implements Serializable {
    private static final long serialVersionUID = 1L;

    public static String environment = "PRODUCTION";

    private final String orderId;
    private final int totalCents;
    private final CustomerProfile customer;
    private String status;
    private transient String sessionToken;

    public OrderSnapshot(String orderId, int totalCents, CustomerProfile customer,
                         String status, String sessionToken) {
        this.orderId = orderId;
        this.totalCents = totalCents;
        this.customer = customer;
        this.status = status;
        this.sessionToken = sessionToken;
    }

    public String orderId() {
        return orderId;
    }

    public int totalCents() {
        return totalCents;
    }

    public CustomerProfile customer() {
        return customer;
    }

    public String status() {
        return status;
    }

    public String sessionToken() {
        return sessionToken;
    }

    public void markShipped() {
        status = "SHIPPED";
    }

    private void readObject(ObjectInputStream input) throws IOException, ClassNotFoundException {
        input.defaultReadObject();
        if (orderId == null || orderId.isBlank() || totalCents < 0 || customer == null) {
            throw new InvalidObjectException("Invalid order snapshot");
        }
        sessionToken = "RESTORED";
    }
}