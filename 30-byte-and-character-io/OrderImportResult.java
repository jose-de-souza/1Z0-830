import java.util.List;

/** Immutable decoded rows and acknowledgement text from an order import. */
public record OrderImportResult(List<String> rows, String acknowledgement) {
    public OrderImportResult {
        rows = List.copyOf(rows);
    }
}