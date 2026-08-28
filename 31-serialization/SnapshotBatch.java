import java.io.Serializable;

/** Serializable root containing multiple related snapshots. */
public record SnapshotBatch(OrderSnapshot[] snapshots) implements Serializable {
    private static final long serialVersionUID = 1L;

    public SnapshotBatch {
        snapshots = snapshots.clone();
    }

    @Override
    public OrderSnapshot[] snapshots() {
        return snapshots.clone();
    }
}