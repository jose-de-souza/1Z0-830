import java.nio.file.Path;
import java.nio.file.Paths;

/** Creates paths and takes them apart. No file is touched: a path is only a name. */
public class PathParts {
    public static void main(String[] args) {
        Path relative = Path.of("exports/2026/orders.csv");
        Path fromParts = Path.of("exports", "2026", "orders.csv");
        Path oldStyle = Paths.get("exports/2026/orders.csv");
        Path absolute = Path.of("/data/exports/orders.csv");
        System.out.println(relative + " " + relative.equals(fromParts) + " " + relative.equals(oldStyle) + " "
                + relative.isAbsolute() + " " + relative.toAbsolutePath().isAbsolute());

        System.out.println(relative.getFileName() + " " + relative.getParent() + " " + relative.getRoot() + " "
                + relative.getNameCount() + " " + relative.getName(0) + " " + relative.getName(2) + " "
                + relative.subpath(0, 2) + " " + relative.subpath(1, 3));

        System.out.println(absolute.getFileName() + " " + absolute.getParent() + " " + absolute.getRoot() + " "
                + absolute.getNameCount() + " " + absolute.getName(0) + " " + absolute.subpath(1, 3));

        Path single = Path.of("orders.csv");
        System.out.println(single.getParent() + " " + single.getNameCount() + " " + Path.of("/").getNameCount() + " "
                + Path.of("/").getFileName() + " " + Path.of("exports/").getNameCount());

        System.out.println(relative.startsWith("exports") + " " + relative.startsWith("exp") + " "
                + relative.endsWith("orders.csv") + " " + relative.endsWith("2026/orders.csv") + " "
                + relative.endsWith(".csv") + " " + relative.toString().endsWith(".csv"));

        StringBuilder names = new StringBuilder();
        for (Path name : relative) {
            names.append('[').append(name).append(']');
        }
        System.out.println(names);
    }
}
