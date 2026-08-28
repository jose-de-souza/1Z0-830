import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintStream;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/** Transports and decodes order import data through byte and character I/O. */
public final class OrderImportIoService {
    public byte[] encode(String text) {
        return text.getBytes(StandardCharsets.UTF_8);
    }

    public byte[] copy(byte[] source) throws IOException {
        try (var input = new ByteArrayInputStream(source);
                var output = new ByteArrayOutputStream()) {
            input.transferTo(output);
            return output.toByteArray();
        }
    }

    public OrderImportResult importOrders(byte[] source) throws IOException {
        var rows = new ArrayList<String>();
        try (var reader = new BufferedReader(new InputStreamReader(
                new ByteArrayInputStream(source), StandardCharsets.UTF_8))) {
            String row;
            while ((row = reader.readLine()) != null) {
                rows.add(row);
            }
        }

        var bytes = new ByteArrayOutputStream();
        try (var writer = new BufferedWriter(new OutputStreamWriter(
                bytes, StandardCharsets.UTF_8))) {
            writer.write("IMPORTED=");
            writer.write(Integer.toString(rows.size()));
        }
        return new OrderImportResult(
                rows, bytes.toString(StandardCharsets.UTF_8));
    }

    public ByteInspection inspect(byte[] source) throws IOException {
        try (var input = new ByteArrayInputStream(source)) {
            byte[] header = new byte[3];
            input.mark(source.length);
            int count = input.read(header);
            input.reset();
            long skipped = input.skip(4);
            int next = input.read();
            return new ByteInspection(
                    input.markSupported(),
                    count,
                    new String(header, 0, count, StandardCharsets.UTF_8),
                    skipped,
                    next);
        }
    }

    public ScanResult scanCommand(String command) {
        try (var scanner = new Scanner(command)) {
            int batchSize = scanner.nextInt();
            String pendingRemainder = scanner.nextLine();
            String label = scanner.nextLine();
            return new ScanResult(batchSize, pendingRemainder.isEmpty(), label);
        }
    }

    public PrintHealth printHealth() throws IOException {
        try (var byteTarget = new ByteArrayOutputStream();
                var characterTarget = new ByteArrayOutputStream();
                var stream = new PrintStream(
                        byteTarget, true, StandardCharsets.UTF_8);
                var writer = new PrintWriter(new OutputStreamWriter(
                        characterTarget, StandardCharsets.UTF_8))) {
            stream.print("OK");
            writer.print("READY");
            writer.flush();
            return new PrintHealth(
                    stream.checkError(),
                    writer.checkError(),
                    byteTarget.toString(StandardCharsets.UTF_8),
                    characterTarget.toString(StandardCharsets.UTF_8));
        }
    }

    public record ByteInspection(boolean markSupported, int count, String header,
                                 long skipped, int nextByte) {
    }

    public record ScanResult(int batchSize, boolean pendingRemainderEmpty, String label) {
    }

    public record PrintHealth(boolean streamError, boolean writerError,
                              String byteText, String characterText) {
    }
}