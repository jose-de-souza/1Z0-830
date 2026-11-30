import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.spi.ToolProvider;
import java.util.stream.Stream;

/**
 * Builds and tests the Ecommerce application with the tools of the JDK alone, in the same way
 * on Linux, macOS and Windows. Run it from this folder:
 *
 * <pre>
 *     java Build.java             build the two libraries and the application
 *     java Build.java test        build, then run the tests
 *     java Build.java solution    build the application with the labs' model solutions, then run all tests
 * </pre>
 */
public class Build {
    private static final String H2 = "h2-2.4.240.jar";
    private static final Path BUILD = Path.of("build");
    private static final Path LIBS = BUILD.resolve("libs");

    public static void main(String[] args) throws Exception {
        String task = args.length == 0 ? "build" : args[0];
        if (!Files.exists(Path.of(H2))) {
            System.err.println("Run this command from the folder 43-ecommerce.");
            System.exit(2);
        }
        switch (task) {
            case "build" -> {
                build(Path.of("src"));
                System.out.println("Built jpa-mini.jar, springboot-mini.jar and ecommerce.jar in build/libs");
            }
            case "test" -> {
                build(Path.of("src"));
                test(Path.of("test"), "jpamini.JpaMiniTest", "springmini.SpringMiniTest", "ecommerce.ApplicationTest");
            }
            case "solution" -> {
                // The model solutions hold only the files they change or add. They are laid over
                // a copy of the application, and the copy is built and tested. The pages with the
                // solution of the web lab are in build/solution/web afterwards.
                Path merged = BUILD.resolve("solution");
                delete(BUILD);
                copy(Path.of("src"), merged.resolve("src"));
                copy(Path.of("test"), merged.resolve("test"));
                copy(Path.of("web"), merged.resolve("web"));
                copy(Path.of("solution", "src"), merged.resolve("src"));
                copy(Path.of("solution", "test"), merged.resolve("test"));
                copy(Path.of("solution", "web"), merged.resolve("web"));
                build(merged.resolve("src"));
                test(merged.resolve("test"), "jpamini.JpaMiniTest", "springmini.SpringMiniTest",
                        "ecommerce.ApplicationTest", "ecommerce.CancelTest", "ecommerce.PriceTest");
            }
            default -> {
                System.err.println("Unknown task '" + task + "'. Use: java Build.java [build|test|solution]");
                System.exit(2);
            }
        }
    }

    /** Two libraries first; the application is then compiled against their JAR files. */
    private static void build(Path sources) throws IOException {
        if (!sources.startsWith(BUILD)) {
            delete(BUILD);
        }
        Files.createDirectories(LIBS);
        Path jpa = LIBS.resolve("jpa-mini.jar");
        Path spring = LIBS.resolve("springboot-mini.jar");
        Path application = LIBS.resolve("ecommerce.jar");

        compile(sources.resolve("jpa-mini"), BUILD.resolve("classes/jpa-mini"), List.of());
        tool("jar", "--create", "--file", jpa.toString(), "-C", BUILD.resolve("classes/jpa-mini").toString(), ".");

        compile(sources.resolve("springboot-mini"), BUILD.resolve("classes/springboot-mini"), List.of());
        tool("jar", "--create", "--file", spring.toString(),
                "-C", BUILD.resolve("classes/springboot-mini").toString(), ".");

        compile(sources.resolve("app"), BUILD.resolve("classes/app"), List.of(jpa, spring, Path.of(H2)));
        // The manifest names the main class and the three JAR files the application needs,
        // relative to its own place, so that "java -jar build/libs/ecommerce.jar" is enough.
        Path manifest = BUILD.resolve("manifest.mf");
        Files.writeString(manifest, "Class-Path: jpa-mini.jar springboot-mini.jar ../../" + H2 + "\n");
        tool("jar", "--create", "--file", application.toString(), "--main-class", "ecommerce.EcommerceApplication",
                "--manifest", manifest.toString(), "-C", BUILD.resolve("classes/app").toString(), ".");
    }

    /** Compiles the tests and runs each test class in a Java process of its own. */
    private static void test(Path sources, String... testClasses) throws IOException, InterruptedException {
        Path application = LIBS.resolve("ecommerce.jar");
        Path classes = BUILD.resolve("classes/test");
        compile(sources, classes, List.of(application));
        String classPath = classes + System.getProperty("path.separator") + application;
        for (String testClass : testClasses) {
            String java = Path.of(System.getProperty("java.home"), "bin", "java").toString();
            Process process = new ProcessBuilder(java, "-cp", classPath, testClass).inheritIO().start();
            int exitCode = process.waitFor();
            if (exitCode != 0) {
                System.exit(exitCode);
            }
        }
    }

    private static void compile(Path sources, Path classes, List<Path> classPath) throws IOException {
        List<String> arguments = new ArrayList<>(List.of("--release", "21", "-Xlint:all", "-Werror",
                "-encoding", "UTF-8", "-d", classes.toString()));
        if (!classPath.isEmpty()) {
            arguments.add("--class-path");
            arguments.add(String.join(System.getProperty("path.separator"),
                    classPath.stream().map(Path::toString).toList()));
        }
        try (Stream<Path> files = Files.walk(sources)) {
            files.filter(file -> file.toString().endsWith(".java")).sorted()
                    .forEach(file -> arguments.add(file.toString()));
        }
        tool("javac", arguments.toArray(String[]::new));
    }

    /** Runs javac or jar inside this Java process; no shell and no PATH are involved. */
    private static void tool(String name, String... arguments) {
        ToolProvider tool = ToolProvider.findFirst(name).orElseThrow();
        if (tool.run(System.out, System.err, arguments) != 0) {
            System.err.println(name + " failed");
            System.exit(1);
        }
    }

    private static void copy(Path from, Path to) throws IOException {
        try (Stream<Path> files = Files.walk(from)) {
            for (Path source : files.toList()) {
                Path target = to.resolve(from.relativize(source).toString());
                if (Files.isDirectory(source)) {
                    Files.createDirectories(target);
                } else {
                    Files.copy(source, target, StandardCopyOption.REPLACE_EXISTING);
                }
            }
        }
    }

    private static void delete(Path folder) throws IOException {
        if (!Files.exists(folder)) {
            return;
        }
        try (Stream<Path> files = Files.walk(folder)) {
            for (Path file : files.sorted(Comparator.reverseOrder()).toList()) {
                Files.delete(file);
            }
        }
    }
}
