import java.io.Serializable;

/** Serializable customer data shared by multiple order snapshots. */
public record CustomerProfile(String customerId, String city) implements Serializable {
    private static final long serialVersionUID = 1L;
}