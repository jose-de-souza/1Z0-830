import java.io.IOException;
import java.io.NotSerializableException;

/** Runs deterministic object graph and serialization lifecycle examples. */
public final class OrderSnapshotApplication {
    private OrderSnapshotApplication() {
    }

        public static void main(String[] args) throws IOException, ClassNotFoundException {
        var customer = new CustomerProfile("C-1", "Lisbon");
        var first = new OrderSnapshot("O-600", 1200, customer, "PAID", "TOKEN-A");
        var second = new OrderSnapshot("O-601", 800, customer, "READY", "TOKEN-B");
        var service = new SnapshotSerializationService();

        byte[] bytes = service.serialize(new SnapshotBatch(new OrderSnapshot[] { first, second }));
        OrderSnapshot.environment = "TEST";
        WarehouseContext.constructorCalls = 0;
        SnapshotBatch restored = service.deserializeBatch(bytes);
        OrderSnapshot[] snapshots = restored.snapshots();

        System.out.println("Restored: " + snapshots[0].orderId() + "/"
                + snapshots[1].orderId());
        System.out.println("Shared customer: "
                + (snapshots[0].customer() == snapshots[1].customer()));
        System.out.println("Transient token: " + snapshots[0].sessionToken());
        System.out.println("Static environment: " + OrderSnapshot.environment);
        System.out.println("Superclass: " + snapshots[0].warehouse()
                + " constructors=" + WarehouseContext.constructorCalls);

        var mutable = new OrderSnapshot(
                "O-602", 500, customer, "READY", "TOKEN-C");
        var versions = service.roundTripVersions(mutable);
        System.out.println("Versions: " + versions.firstStatus() + "/"
                + versions.secondStatus() + "/" + versions.thirdStatus());
        System.out.println("Handles: " + versions.firstSameAsSecond()
                + "/" + versions.firstSameAsThird());

        try {
            service.serialize(new DeliveryEnvelope(new LiveConnection()));
        } catch (NotSerializableException exception) {
            System.out.println("Rejected graph: " + exception.getClass().getSimpleName());
        }
    }

    private record DeliveryEnvelope(LiveConnection connection)
            implements java.io.Serializable {
        private static final long serialVersionUID = 1L;
    }

    private static final class LiveConnection {
    }
}