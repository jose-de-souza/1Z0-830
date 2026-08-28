import java.io.IOException;
import java.nio.charset.StandardCharsets;

/** Runs deterministic byte, character, scanner, and print-stream operations. */
public final class OrderImportIoApplication {
    private OrderImportIoApplication() {
    }

        public static void main(String[] args) throws IOException {
        var io = new OrderImportIoService();
        String payload = "O-500,caf\u00E9\nO-501,tea\n";
        byte[] encoded = io.encode(payload);
        byte[] copied = io.copy(encoded);
        OrderImportResult result = io.importOrders(copied);

        System.out.println("UTF-8 bytes/chars: " + encoded.length + "/" + payload.length());
        System.out.println("Copied equal: "
                + java.util.Arrays.equals(encoded, copied));
        System.out.println("Rows: " + visible(result.rows().toString()));
        System.out.println("Acknowledgement: " + result.acknowledgement());

        var inspection = io.inspect("HDR|O-500".getBytes(StandardCharsets.UTF_8));
        System.out.println("Inspection: mark=" + inspection.markSupported()
                + " count=" + inspection.count()
                + " header=" + inspection.header()
                + " skipped=" + inspection.skipped()
                + " next=" + (char) inspection.nextByte());

        var scan = io.scanCommand("2\nNIGHT BATCH\n");
        System.out.println("Scanner: size=" + scan.batchSize()
                + " remainderEmpty=" + scan.pendingRemainderEmpty()
                + " label=" + scan.label());

        var health = io.printHealth();
        System.out.println("Print health: " + health.streamError()
                + "/" + health.writerError()
                + " text=" + health.byteText() + "/" + health.characterText());
    }

    private static String visible(String text) {
        return text.replace("\u00E9", "<U+00E9>");
    }
}