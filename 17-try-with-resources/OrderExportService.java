import java.io.IOException;

/** Owns resources for successful and failing order export operations. */
public final class OrderExportService {
    public void exportSuccessfully(String orderId) throws IOException {
        var writer = new OrderExportWriter("daily.csv", false);
        try (writer) {
            writer.write(orderId);
        }
    }

    public void exportWithBodyFailure(String orderId) throws IOException {
        try (var session = new ExportSession("warehouse", true);
                var writer = new OrderExportWriter("failed.csv", true)) {
            writer.write(orderId, session);
            throw new IOException("export body failed: " + orderId);
        }
    }

    public void exportWithCloseFailure(String orderId) throws IOException {
        try (var session = new ExportSession("archive", true);
                var writer = new OrderExportWriter("archive.csv", true)) {
            writer.write(orderId, session);
        }
    }
}