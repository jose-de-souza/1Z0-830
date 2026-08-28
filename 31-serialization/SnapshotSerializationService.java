import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputFilter;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

/** Serializes trusted order snapshots and applies defensive read limits. */
public final class SnapshotSerializationService {
    public byte[] serialize(Object value) throws IOException {
        try (var bytes = new ByteArrayOutputStream();
                var output = new ObjectOutputStream(bytes)) {
            output.writeObject(value);
            return bytes.toByteArray();
        }
    }

    public SnapshotBatch deserializeBatch(byte[] bytes)
            throws IOException, ClassNotFoundException {
        try (var input = new ObjectInputStream(new ByteArrayInputStream(bytes))) {
            input.setObjectInputFilter(info -> {
                if (info.depth() > 10 || info.references() > 100 || info.arrayLength() > 20) {
                    return ObjectInputFilter.Status.REJECTED;
                }
                return ObjectInputFilter.Status.UNDECIDED;
            });
            return (SnapshotBatch) input.readObject();
        }
    }

    public VersionResult roundTripVersions(OrderSnapshot snapshot)
            throws IOException, ClassNotFoundException {
        byte[] bytes;
        try (var target = new ByteArrayOutputStream();
                var output = new ObjectOutputStream(target)) {
            output.writeObject(snapshot);
            snapshot.markShipped();
            output.writeObject(snapshot);
            output.reset();
            output.writeObject(snapshot);
            bytes = target.toByteArray();
        }

        try (var input = new ObjectInputStream(new ByteArrayInputStream(bytes))) {
            var first = (OrderSnapshot) input.readObject();
            var second = (OrderSnapshot) input.readObject();
            var third = (OrderSnapshot) input.readObject();
            return new VersionResult(
                    first.status(), second.status(), third.status(),
                    first == second, first == third);
        }
    }

    public record VersionResult(String firstStatus, String secondStatus, String thirdStatus,
                                boolean firstSameAsSecond, boolean firstSameAsThird) {
    }
}