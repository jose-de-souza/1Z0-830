import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;

/** Runs deterministic NIO.2 operations in a temporary workspace. */
public final class OrderExportFileApplication {
    private OrderExportFileApplication() {
    }

    public static void main(String[] args) throws IOException {
        var files = new OrderExportFileService();
        ExportWorkspace workspace = files.createWorkspace();
        try {
            var first = files.writePending(workspace, "O-400.csv", "O-400,READY\n");
            var second = files.writePending(workspace, "O-401.csv", "O-401,HOLD\n");
            Files.writeString(workspace.ignored().resolve("secret.csv"), "hidden\n");

            var normalized = workspace.root()
                    .resolve("pending")
                    .resolve("..")
                    .resolve("archive")
                    .normalize();
            System.out.println("Normalized: "
                    + OrderExportFileService.portable(workspace.root().relativize(normalized)));

            var copied = files.copyToArchive(workspace, first, "O-400-copy.csv");
            var moved = files.moveToArchive(workspace, second);
            System.out.println("Root entries: " + files.listRoot(workspace));
            System.out.println("CSV files: " + files.findCsvFiles(workspace, 2));

            var attributes = files.attributes(copied);
            System.out.println("Copied attributes: size=" + attributes.size()
                    + " regular=" + attributes.isRegularFile());
            System.out.println("Moved: "
                    + OrderExportFileService.portable(workspace.root().relativize(moved))
                    + " sourceExists=" + Files.exists(second, LinkOption.NOFOLLOW_LINKS));

            var summary = files.summarizeWithoutIgnored(workspace);
            System.out.println("Visited directories: " + summary.directories());
            System.out.println("Visited files: " + summary.files());
        } finally {
            files.deleteTree(workspace.root());
            System.out.println("Workspace removed: " + Files.notExists(workspace.root()));
        }
    }
}