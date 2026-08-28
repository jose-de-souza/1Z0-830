import java.nio.file.Path;

/** Paths belonging to one temporary order-export workspace. */
public record ExportWorkspace(Path root, Path pending, Path archive, Path ignored) {
}