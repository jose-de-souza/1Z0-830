import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.PathMatcher;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * Checks that the course does what its lessons say.
 *
 * <p>Run it from the repository root with nothing but a JDK (21 or later):
 *
 * <pre>
 *     java Verify.java            every unit and every link
 *     java Verify.java 02 18      only the units whose folder starts with 02 or 18
 * </pre>
 *
 * <p>It performs four checks:
 *
 * <ol>
 *   <li>In every unit lesson it finds each block of JDK commands ({@code javac}, {@code java},
 *       {@code jar}, {@code jdeps}, {@code jlink}) that
 *       is followed by an "Expected output" block, runs the commands in a temporary copy of the
 *       unit folder, and compares what the program prints with what the lesson says.
 *   <li>It runs every Java file under a unit's traps/, quiz/ and solution/ folders and confirms
 *       what the file itself states: that it does not compile, what it prints, or what it throws.
 *   <li>In every Markdown page of a unit it finds each block that is introduced as a quotation,
 *       by a line such as "From [`web/app.js`](web/app.js):", and confirms that the lines of the
 *       block stand in that file, one after the other. Indentation and empty lines are ignored.
 *   <li>It follows every relative link in every Markdown file and checks that the file and the
 *       heading it points to exist.
 * </ol>
 *
 * <p>Nothing is skipped silently: a unit without a block it can run is listed as NOT CHECKED. The
 * exit code is 0 only when nothing failed.
 *
 * <p>Every check starts a Java process of its own and then waits for it, so each check runs on a
 * virtual thread and many of them wait at the same time. The number of processes running at once
 * is limited to half the processors of the machine; set another number, or 1 for one check after
 * another, with {@code java -Dverify.jobs=1 Verify.java}. A unit folder that contains a file named
 * {@code .verify-alone} is checked before the others, one check at a time, with nothing else
 * running: use it for units whose programs depend on timing. The report is always in unit order.
 */
public class Verify {

    /**
     * The commands a lesson block or a case may contain: tools of the JDK, mkdir, and the java
     * launcher of a runtime image that an earlier jlink command built, as in image/bin/java.
     */
    private static final String COMMAND = "(javac|java|jar|jdeps|jlink|mkdir|[\\w./-]+/bin/java) .+";

    /** A lesson with this comment is checked with all the preparing commands that came before. */
    private static final String BUILDS_UP = "<!-- verify: commands build on each other -->";

    private static final Pattern FENCE = Pattern.compile("```(\\w*)\\n(.*?)\\n```", Pattern.DOTALL);
    private static final Pattern QUOTED_FROM = Pattern.compile("From \\[`[^`]+`\\]\\(([^)\\s]+)\\)");
    private static final Pattern LINK = Pattern.compile("\\]\\(([^)\\s]+)\\)");
    private static final Pattern HEADING = Pattern.compile("^#{1,6}\\s+(.*?)\\s*#*\\s*$");

    private static final String CASE_FILE = "Case.txt";
    private static final String EXAM_PREFIX = "exam-";
    private static final String ALONE_MARKER = ".verify-alone";
    private static final int JOBS = Math.max(1,
            Integer.getInteger("verify.jobs", Runtime.getRuntime().availableProcessors() / 2));
    private static final Semaphore PROCESSES = new Semaphore(JOBS);

    private static final List<String> failures = new ArrayList<>();
    private static final List<String> notChecked = new ArrayList<>();
    private static int passed;

    /** One program to run. Its task returns null when all is well, otherwise the problem. */
    private record Check(String label, boolean quietWhenPassed, Callable<String> task) {
    }

    /** The checks of one unit, with the results they will have once they have run. */
    private record UnitChecks(String name, String notCheckedReason, List<Check> checks, List<Future<String>> results) {
    }

    public static void main(String[] args) throws IOException {
        Path root = Path.of("").toAbsolutePath();
        if (!Files.exists(root.resolve("Verify.java"))) {
            System.err.println("Run this command from the repository root: java Verify.java");
            System.exit(2);
        }
        List<Path> units;
        try (Stream<Path> children = Files.list(root)) {
            units = children.filter(Files::isDirectory)
                    .filter(directory -> directory.getFileName().toString().matches("\\d\\d-.+"))
                    .filter(directory -> selected(directory, args))
                    .sorted()
                    .toList();
        }
        List<UnitChecks> planned = new ArrayList<>();
        for (Path unit : units) {
            planned.add(plan(unit));
        }
        try (ExecutorService workers = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int index = 0; index < units.size(); index++) {
                if (Files.exists(units.get(index).resolve(ALONE_MARKER))) {
                    for (Check check : planned.get(index).checks()) {
                        Future<String> result = workers.submit(check.task());
                        planned.get(index).results().add(result);
                        waitFor(result);
                    }
                }
            }
            for (UnitChecks unit : planned) {
                if (unit.results().isEmpty()) {
                    for (Check check : unit.checks()) {
                        unit.results().add(workers.submit(check.task()));
                    }
                }
            }
            for (UnitChecks unit : planned) {
                report(unit);
            }
        }
        if (args.length == 0) {
            checkLinks(root);
        }

        System.out.println();
        if (!notChecked.isEmpty()) {
            System.out.println("NOT CHECKED");
            notChecked.forEach(line -> System.out.println("  " + line));
        }
        if (!failures.isEmpty()) {
            System.out.println("FAILED");
            failures.forEach(line -> System.out.println("  " + line));
        }
        System.out.printf("%d passed, %d failed, %d not checked%n", passed, failures.size(), notChecked.size());
        System.exit(failures.isEmpty() ? 0 : 1);
    }

    private static boolean selected(Path unit, String[] prefixes) {
        if (prefixes.length == 0) {
            return true;
        }
        String name = unit.getFileName().toString();
        return Stream.of(prefixes).anyMatch(name::startsWith);
    }

    // ---------------------------------------------------------------- documented commands

    /** One block of commands and the output the lesson promises for it. */
    private record Documented(List<String> commands, String expectedOutput) {
    }

    /** Lists what there is to run for one unit, without running anything. */
    private static UnitChecks plan(Path unit) throws IOException {
        String name = unit.getFileName().toString();
        Path lesson = unit.resolve("unit-" + name.substring(0, 2) + ".md");
        if (!Files.exists(lesson)) {
            return new UnitChecks(name, "no lesson file " + lesson.getFileName(), List.of(), new ArrayList<>());
        }
        List<Check> checks = new ArrayList<>(statedFiles(unit));
        checks.addAll(quotedBlocks(unit));
        List<Documented> blocks = documentedBlocks(read(lesson));
        int number = 0;
        for (Documented block : blocks) {
            number++;
            String label = name + (blocks.size() > 1 ? " (block " + number + ")" : "");
            checks.add(new Check(label, false, () -> runAndCompare(unit, block)));
        }
        // A unit of mock exams has no commands in its lesson; its questions are what is checked.
        String reason = blocks.isEmpty() && examFolders(unit).isEmpty()
                ? "no javac/java command block followed by an expected output" : null;
        return new UnitChecks(name, reason, checks, new ArrayList<>());
    }

    /** Prints and counts the results of one unit, waiting for those that are still running. */
    private static void report(UnitChecks unit) {
        for (int index = 0; index < unit.checks().size(); index++) {
            Check check = unit.checks().get(index);
            String problem = waitFor(unit.results().get(index));
            if (problem == null) {
                passed++;
                if (!check.quietWhenPassed()) {
                    System.out.println("ok           " + check.label());
                }
            } else {
                failures.add(check.label() + ": " + problem);
                System.out.println("FAILED       " + check.label());
            }
        }
        if (unit.notCheckedReason() != null) {
            notChecked.add(unit.name() + ": " + unit.notCheckedReason());
            System.out.println("not checked  " + unit.name());
        }
    }

    private static String waitFor(Future<String> result) {
        try {
            return result.get();
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            return "interrupted";
        } catch (ExecutionException failed) {
            return "the check itself failed: " + failed.getCause();
        }
    }

    // ---------------------------------------------------------------- traps, questions, solutions

    /**
     * Every Java file under traps/, quiz/ and solution/ is one self-contained program that states,
     * in comments at its top, what must happen when it is run with {@code java File.java}:
     *
     * <pre>
     *     // expect: does not compile
     *     // message: incompatible types          (optional, repeatable: text the compiler must print)
     *
     *     // expect: output
     *     // > first line printed
     *     // > second line printed
     *
     *     // options: -ea                         (optional: options for the java command)
     *     // files: Labels.properties             (optional: files of the unit folder the program reads)
     *
     *     // expect: throws java.lang.ArithmeticException
     *     // > a line printed before the exception  (optional, repeatable)
     * </pre>
     */
    private static List<Check> statedFiles(Path unit) throws IOException {
        List<Check> checks = new ArrayList<>();
        List<String> folders = new ArrayList<>(List.of("traps", "quiz", "solution"));
        folders.addAll(examFolders(unit));
        for (String folder : folders) {
            Path directory = unit.resolve(folder);
            if (!Files.isDirectory(directory)) {
                continue;
            }
            List<Path> files;
            try (Stream<Path> children = Files.list(directory)) {
                files = children.filter(file -> file.toString().endsWith(".java")
                        || Files.isRegularFile(file.resolve(CASE_FILE))).sorted().toList();
            }
            for (Path file : files) {
                String label = unit.getFileName() + "/" + folder + "/" + file.getFileName();
                checks.add(new Check(label, true,
                        () -> Files.isDirectory(file) ? statedCaseProblem(file) : statedProblem(file)));
            }
            if (folder.startsWith(EXAM_PREFIX)) {
                checks.add(new Check(unit.getFileName() + "/" + folder + " (keys and blueprint)", false,
                        () -> examProblem(unit, folder, files)));
            }
        }
        return checks;
    }

    /** The folders of a unit that hold the questions of a mock exam: exam-1, exam-2 and so on. */
    private static List<String> examFolders(Path unit) throws IOException {
        try (Stream<Path> children = Files.list(unit)) {
            return children.filter(Files::isDirectory).map(child -> child.getFileName().toString())
                    .filter(name -> name.startsWith(EXAM_PREFIX)).sorted().toList();
        }
    }

    /**
     * A mock exam is a folder exam-N of question files next to two pages, exam-N.md with the
     * questions and exam-N-answers.md with the keys. Each question file states, besides what its
     * code does, the key and the objective:
     *
     * <pre>
     *     // objective: Handling Exceptions
     *     // key: B, D
     * </pre>
     *
     * This check confirms that the answers page gives the same key for every question, and that the
     * exam has as many questions for each objective as the table under the heading "Blueprint" in
     * the unit's lesson says.
     */
    private static String examProblem(Path unit, String folder, List<Path> questions) throws IOException {
        List<String> problems = new ArrayList<>();
        Path answersFile = unit.resolve(folder + "-answers.md");
        if (!Files.exists(answersFile)) {
            return "no " + answersFile.getFileName();
        }
        Map<Integer, String> answers = new TreeMap<>();
        Matcher answer = Pattern.compile("(?m)^## Question (\\d+)\\s+\\*\\*Answer:\\*\\* *([A-F, ]+)$")
                .matcher(read(answersFile));
        while (answer.find()) {
            answers.put(Integer.parseInt(answer.group(1)), answer.group(2).strip());
        }
        Map<String, Integer> tally = new TreeMap<>();
        for (Path question : questions) {
            String name = question.getFileName().toString();
            Path source = Files.isDirectory(question) ? question.resolve(CASE_FILE) : question;
            List<String> lines = read(source).lines().toList();
            String key = stated(lines, "// key:").stream().findFirst().orElse(null);
            String objective = stated(lines, "// objective:").stream().findFirst().orElse(null);
            Matcher number = Pattern.compile("Q(\\d+)").matcher(name);
            if (key == null || objective == null || !number.lookingAt()) {
                problems.add(name + ": needs a name like Q07, a '// key:' and an '// objective:' line");
                continue;
            }
            tally.merge(objective, 1, Integer::sum);
            String keyed = answers.remove(Integer.parseInt(number.group(1)));
            if (!key.equals(keyed)) {
                problems.add(name + ": the file says " + key + ", the answers page says " + keyed);
            }
        }
        answers.keySet().forEach(left -> problems.add("question " + left + " of the answers page has no file"));

        Path lesson = unit.resolve("unit-" + unit.getFileName().toString().substring(0, 2) + ".md");
        String text = read(lesson);
        int start = text.indexOf("\n## Blueprint");
        Map<String, Integer> blueprint = new TreeMap<>();
        if (start >= 0) {
            int end = text.indexOf("\n## ", start + 1);
            Matcher row = Pattern.compile("(?m)^\\| *([^|]+?) *\\| *(\\d+) *\\|")
                    .matcher(text.substring(start, end < 0 ? text.length() : end));
            while (row.find()) {
                blueprint.put(row.group(1), Integer.parseInt(row.group(2)));
            }
        }
        if (blueprint.isEmpty()) {
            problems.add("the lesson has no table of objectives and numbers under a heading 'Blueprint'");
        } else if (!blueprint.equals(tally)) {
            problems.add("questions per objective differ from the blueprint:\n      blueprint " + blueprint
                    + "\n      exam      " + tally);
        }
        return problems.isEmpty() ? null : String.join("\n", problems);
    }

    private static List<String> stated(List<String> lines, String prefix) {
        return lines.stream().filter(line -> line.startsWith(prefix))
                .map(line -> line.substring(prefix.length()).strip()).filter(text -> !text.isEmpty()).toList();
    }

    private static String statedProblem(Path file) throws IOException {
        List<String> lines = read(file).lines().toList();
        String expect = lines.stream().filter(line -> line.startsWith("// expect:"))
                .map(line -> line.substring("// expect:".length()).strip()).findFirst().orElse(null);
        if (expect == null) {
            return "no '// expect:' line says what must happen";
        }
        Path work = Files.createTempDirectory("verify-");
        try {
            Files.copy(file, work.resolve(file.getFileName()));
            for (String names : stated(lines, "// files:")) {
                for (String name : names.split(" +")) {
                    Files.copy(file.getParent().getParent().resolve(name), work.resolve(name));
                }
            }
            List<String> arguments = new ArrayList<>();
            for (String options : stated(lines, "// options:")) {
                arguments.addAll(List.of(options.split(" +")));
            }
            arguments.add(file.getFileName().toString());
            Result result = run(work, "java", arguments);
            return judge(expect, lines, result.output());
        } finally {
            deleteTree(work);
        }
    }

    /**
     * A folder under traps/, quiz/ or solution/ that contains Case.txt is one program of several
     * source files, usually in packages. Case.txt holds the same lines as the top of a single file,
     * plus the class to start:
     *
     * <pre>
     *     // expect: output
     *     // main: shop.app.Main
     *     // > first line printed
     * </pre>
     *
     * All Java files of the folder are compiled together with {@code javac -d out}. If one of them
     * is a {@code module-info.java}, the folder is taken as a set of modules, one subfolder per
     * module: it is compiled with {@code --module-source-path}, and the {@code // main:} line names
     * module and class, as in {@code shop.app/shop.app.Main}.
     *
     * <p>A case that needs other tools lists its commands itself, one in each line that starts with
     * {@code // $}, for example {@code // $ jar --create --file app.jar -C out .}. They run in a copy
     * of the folder, and the expectation is about the last of them: {@code output}, {@code throws},
     * or {@code fails} with {@code // message:} lines for a command that must end with an error.
     */
    private static String statedCaseProblem(Path folder) throws IOException {
        List<String> lines = read(folder.resolve(CASE_FILE)).lines().toList();
        String expect = stated(lines, "// expect:").stream().findFirst().orElse(null);
        if (expect == null) {
            return "no '// expect:' line in " + CASE_FILE + " says what must happen";
        }
        Path work = Files.createTempDirectory("verify-");
        try {
            copyTree(folder, work);
            List<String> commands = stated(lines, "// $");
            if (!commands.isEmpty()) {
                return judge(expect, lines, runCommands(work, commands));
            }
            List<String> sources;
            try (Stream<Path> files = Files.walk(work)) {
                sources = files.filter(file -> file.toString().endsWith(".java"))
                        .map(file -> work.relativize(file).toString().replace('\\', '/')).sorted().toList();
            }
            // A case with a module-info.java is a set of modules, one folder per module.
            boolean modular = sources.stream().anyMatch(source -> source.endsWith("module-info.java"));
            List<String> compile = new ArrayList<>(List.of("--release", "21", "-d", "out"));
            if (modular) {
                compile.addAll(List.of("--module-source-path", "."));
            }
            compile.addAll(sources);
            Result compiled = run(work, "javac", compile);
            if (compiled.exitCode() != 0 || expect.equals("does not compile")) {
                return expect.equals("does not compile") ? judge(expect, lines, compiled.output())
                        : "it does not compile:\n" + indent(compiled.output());
            }
            String main = stated(lines, "// main:").stream().findFirst().orElse(null);
            if (main == null) {
                return "no '// main:' line in " + CASE_FILE + " names the class to start";
            }
            List<String> arguments = new ArrayList<>();
            for (String options : stated(lines, "// options:")) {
                arguments.addAll(List.of(options.split(" +")));
            }
            arguments.addAll(modular ? List.of("--module-path", "out", "--module", main) : List.of("-cp", "out", main));
            return judge(expect, lines, run(work, "java", arguments).output());
        } finally {
            deleteTree(work);
        }
    }

    /**
     * Runs the commands of a case one after the other. Each but the last must succeed; what the
     * last one prints is returned for judging. A problem on the way is returned in its place, and
     * then fails the comparison with a text that says which command it was.
     */
    private static String runCommands(Path work, List<String> commands) throws IOException {
        String last = "";
        for (int i = 0; i < commands.size(); i++) {
            String command = commands.get(i);
            if (!command.matches(COMMAND)) {
                return "'" + command + "' is not a command a case may run";
            }
            List<String> words = new ArrayList<>(List.of(command.split("\\s+")));
            String tool = words.remove(0);
            if (tool.equals("mkdir")) {
                for (String directory : words) {
                    Files.createDirectories(work.resolve(directory));
                }
                continue;
            }
            Result result = run(work, tool, expand(work, words));
            if (i < commands.size() - 1 && result.exitCode() != 0) {
                return "`" + command + "` failed before the last command was reached:\n" + result.output();
            }
            last = (result.exitCode() == 0 ? "" : "exit code " + result.exitCode() + "\n") + result.output();
        }
        return last;
    }

    private static String judge(String expect, List<String> lines, String printed) {
        {
            if (expect.equals("fails")) {
                if (!printed.startsWith("exit code ")) {
                    return "the last command succeeds, but the case says it fails:\n" + indent(printed);
                }
                for (String message : stated(lines, "// message:")) {
                    if (!printed.contains(message)) {
                        return "the last command does not say '" + message + "':\n" + indent(printed);
                    }
                }
                return null;
            }
            if (expect.equals("does not compile")) {
                if (!printed.contains("error:")) {
                    return "it compiles, but the file says it does not";
                }
                for (String message : stated(lines, "// message:")) {
                    if (!printed.contains(message)) {
                        return "the compiler does not say '" + message + "':\n" + indent(printed);
                    }
                }
                return null;
            }
            if (expect.startsWith("throws ")) {
                String exception = expect.substring("throws ".length()).strip();
                if (!printed.contains(exception)) {
                    return "it does not throw " + exception + ":\n" + indent(printed);
                }
                for (String line : stated(lines, "// >")) {
                    if (!printed.contains(line)) {
                        return "it does not print '" + line + "' before it throws:\n" + indent(printed);
                    }
                }
                return null;
            }
            if (expect.equals("output")) {
                String expected = normalise(lines.stream().filter(line -> line.startsWith("// >"))
                        .map(line -> line.length() > 5 ? line.substring(5) : "").reduce((a, b) -> a + "\n" + b).orElse(""));
                String actual = normalise(printed);
                return same(expected, actual) ? null : "output differs from the file's own statement\n" + difference(expected, actual);
            }
            return "unknown expectation '" + expect + "'";
        }
    }

    // ---------------------------------------------------------------- quoted blocks

    /** One fenced block of a page and the file of the unit it says it is taken from. */
    private record Quoted(String file, String block) {
    }

    /**
     * One check for each Markdown page of the unit that quotes files. A block is a quotation when
     * the last line before it names its file as "From [`web/app.js`](web/app.js)".
     */
    private static List<Check> quotedBlocks(Path unit) throws IOException {
        List<Path> pages;
        try (Stream<Path> children = Files.list(unit)) {
            pages = children.filter(file -> file.toString().endsWith(".md")).sorted().toList();
        }
        List<Check> checks = new ArrayList<>();
        for (Path page : pages) {
            String text = read(page);
            List<Quoted> quotes = new ArrayList<>();
            Matcher fence = FENCE.matcher(text);
            int previousEnd = 0;
            while (fence.find()) {
                String before = text.substring(previousEnd, fence.start()).stripTrailing();
                String lastLine = before.substring(before.lastIndexOf('\n') + 1);
                Matcher from = QUOTED_FROM.matcher(lastLine);
                if (from.find()) {
                    quotes.add(new Quoted(from.group(1), fence.group(2)));
                }
                previousEnd = fence.end();
            }
            if (!quotes.isEmpty()) {
                String label = unit.getFileName() + "/" + page.getFileName() + " (" + quotes.size() + " quoted blocks)";
                checks.add(new Check(label, false, () -> quotedProblem(unit, quotes)));
            }
        }
        return checks;
    }

    /** Returns null when every quoted block stands in its file, otherwise the first that does not. */
    private static String quotedProblem(Path unit, List<Quoted> quotes) {
        for (Quoted quote : quotes) {
            Path file = unit.resolve(quote.file());
            if (!Files.isRegularFile(file)) {
                return "quoted file " + quote.file() + " does not exist";
            }
            List<String> wanted = significantLines(quote.block());
            if (Collections.indexOfSubList(significantLines(read(file)), wanted) < 0) {
                return "these lines are not in " + quote.file() + ", or not one after the other:\n"
                        + indent(String.join("\n", wanted));
            }
        }
        return null;
    }

    private static List<String> significantLines(String text) {
        return text.lines().map(String::strip).filter(line -> !line.isEmpty()).toList();
    }

    // ---------------------------------------------------------------- documented output

    /** Finds command blocks whose next fenced block is introduced by the words "Expected output". */
    private static List<Documented> documentedBlocks(String lesson) {
        List<Documented> blocks = new ArrayList<>();
        Matcher fence = FENCE.matcher(lesson);
        List<int[]> spans = new ArrayList<>();
        List<String> bodies = new ArrayList<>();
        while (fence.find()) {
            spans.add(new int[] {fence.start(), fence.end()});
            bodies.add(fence.group(2));
        }
        // A lesson may compile in one block and run in the next: preparation carries over.
        // In a lesson that says so, it carries over to the end, as for a reader who works
        // through the commands in order: later blocks use the files that earlier ones built.
        boolean buildsUp = lesson.contains(BUILDS_UP);
        List<String> preparation = new ArrayList<>();
        for (int i = 0; i + 1 < bodies.size(); i++) {
            List<String> lines = bodies.get(i).lines().map(String::strip).filter(line -> !line.isEmpty()).toList();
            boolean commands = !lines.isEmpty() && lines.stream().allMatch(line -> line.matches(COMMAND));
            if (!commands) {
                continue;
            }
            String between = lesson.substring(spans.get(i)[1], spans.get(i + 1)[0]);
            boolean runs = lines.stream().anyMatch(Verify::prints);
            if (runs && between.toLowerCase().contains("expected output")) {
                List<String> all = new ArrayList<>(preparation);
                all.addAll(lines);
                blocks.add(new Documented(all, bodies.get(i + 1)));
                preparation.clear();
                if (buildsUp) {
                    all.stream().filter(line -> !prints(line)).forEach(preparation::add);
                }
            } else {
                lines.stream().filter(line -> !prints(line)).forEach(preparation::add);
            }
        }
        return blocks;
    }

    /** java and jdeps are run for what they print; the other tools prepare and must succeed. */
    private static boolean prints(String command) {
        return command.matches("(java|jdeps|\\S+/bin/java) .+");
    }

    /** Returns null when the output matches the lesson, otherwise a description of the problem. */
    private static String runAndCompare(Path unit, Documented block) throws IOException {
        Path work = Files.createTempDirectory("verify-");
        try {
            copyTree(unit, work);
            StringBuilder output = new StringBuilder();
            List<String> launches = new ArrayList<>();
            for (String command : block.commands()) {
                List<String> words = new ArrayList<>(List.of(command.split("\\s+")));
                String tool = words.remove(0);
                if (tool.equals("mkdir")) {
                    for (String directory : words) {
                        Files.createDirectories(work.resolve(directory));
                    }
                    continue;
                }
                Result result = run(work, tool, expand(work, words));
                if (!prints(command) && result.exitCode() != 0) {
                    return "`" + command + "` failed:\n" + indent(result.output());
                }
                if (prints(command)) {
                    output.append(result.output());
                    launches.add(normalise(result.output()));
                }
            }
            String expected = normalise(block.expectedOutput());
            String actual = normalise(output.toString());
            // Several launches either print the block together or, as in "both launches", each print it.
            boolean matches = same(expected, actual) || launches.stream().allMatch(launch -> same(expected, launch));
            return matches ? null : "output differs from the lesson\n" + difference(expected, actual);
        } finally {
            deleteTree(work);
        }
    }

    private record Result(int exitCode, String output) {
    }

    /**
     * Runs javac or java from the JDK that runs this program; no shell and no PATH involved. Waits
     * for a free slot first, so that no more than the configured number of processes run at once.
     */
    private static Result run(Path directory, String tool, List<String> arguments) throws IOException {
        boolean ownImage = tool.contains("/");
        String executable = ownImage ? directory.resolve(tool).toString()
                : Path.of(System.getProperty("java.home"), "bin", tool).toString();
        List<String> command = new ArrayList<>(List.of(executable));
        // A check is a short program: one compiler level and the simplest collector start fastest
        // and keep a dozen processes from competing for the processors with helper threads.
        for (String option : List.of("-XX:+UseSerialGC", "-XX:TieredStopAtLevel=1")) {
            command.add(tool.equals("java") || ownImage ? option : "-J" + option);
        }
        // The JDK translates its messages on a machine whose language is German, Japanese or
        // Chinese. The lessons quote the English ones, so every tool is asked for English.
        if (tool.equals("java") || ownImage) {
            command.add("-Dfile.encoding=UTF-8");
            command.add("-Dstdout.encoding=UTF-8");
            command.add("-Dstderr.encoding=UTF-8");
            command.add("-Duser.language=en");
            // Numbers and dates are formatted the German way on purpose: a program whose output
            // depends on the language of the machine then fails here, on every system.
            command.add("-Duser.language.format=de");
            command.add("-Duser.country.format=DE");
            // A line that a program writes into a file ends with one byte on every system, so
            // the file sizes the lessons state are the same on Windows.
            command.add("-Dline.separator=\n");
        } else {
            command.add("-J-Duser.language=en");
            if (tool.equals("javac")) {
                command.add("-encoding");
                command.add("UTF-8");
            }
        }
        command.addAll(arguments);
        Path log = Files.createTempFile("verify-", ".log");
        boolean mayRun = false;
        try {
            PROCESSES.acquire();
            mayRun = true;
            Process process = new ProcessBuilder(command).directory(directory.toFile())
                    .redirectErrorStream(true).redirectOutput(log.toFile()).start();
            if (!process.waitFor(2, TimeUnit.MINUTES)) {
                process.destroyForcibly();
                return new Result(-1, "timed out after two minutes");
            }
            return new Result(process.exitValue(), Files.readString(log, StandardCharsets.UTF_8));
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            return new Result(-1, "interrupted");
        } finally {
            if (mayRun) {
                PROCESSES.release();
            }
            Files.deleteIfExists(log);
        }
    }

    /** Expands patterns such as *.java, which a shell would expand, and class-path separators. */
    private static List<String> expand(Path directory, List<String> words) throws IOException {
        List<String> expanded = new ArrayList<>();
        String previous = "";
        for (String word : words) {
            if (previous.matches("-cp|-classpath|--class-path|-p|--module-path")) {
                expanded.add(word.replace(":", System.getProperty("path.separator")));
            } else if (word.contains("*")) {
                // The word is split by hand: Windows refuses a path that contains a star.
                int slash = word.lastIndexOf('/');
                Path folder = slash < 0 ? directory : directory.resolve(word.substring(0, slash));
                PathMatcher matcher = FileSystems.getDefault().getPathMatcher("glob:" + word.substring(slash + 1));
                try (Stream<Path> files = Files.list(folder)) {
                    files.filter(file -> matcher.matches(file.getFileName())).sorted()
                            .forEach(file -> expanded.add(directory.relativize(file).toString().replace('\\', '/')));
                }
            } else {
                expanded.add(word);
            }
            previous = word;
        }
        return expanded;
    }

    // ---------------------------------------------------------------- links

    private static void checkLinks(Path root) throws IOException {
        List<Path> pages;
        try (Stream<Path> files = Files.walk(root)) {
            pages = files.filter(file -> file.toString().endsWith(".md"))
                    .filter(file -> !root.relativize(file).toString().startsWith("."))
                    .filter(file -> !Set.of("AGENTS.md", "CLAUDE.md").contains(file.getFileName().toString()))
                    .sorted()
                    .toList();
        }
        Map<Path, Set<String>> anchorsByPage = new HashMap<>();
        int links = 0;
        int broken = 0;
        for (Path page : pages) {
            Matcher link = LINK.matcher(FENCE.matcher(read(page)).replaceAll(""));
            while (link.find()) {
                String target = link.group(1);
                if (target.matches("[a-zA-Z][a-zA-Z0-9+.-]*:.*")) {
                    continue; // an address on the web, not a file of this repository
                }
                links++;
                String[] parts = target.split("#", 2);
                Path destination = parts[0].isEmpty() ? page : page.getParent().resolve(parts[0]).normalize();
                String problem = null;
                if (!Files.exists(destination)) {
                    problem = "no such file";
                } else if (parts.length == 2 && destination.toString().endsWith(".md")) {
                    Set<String> anchors = anchorsByPage.computeIfAbsent(destination, Verify::anchors);
                    if (!anchors.contains(parts[1])) {
                        problem = "no such heading";
                    }
                }
                if (problem != null) {
                    broken++;
                    failures.add("link in " + root.relativize(page) + " -> " + target + " (" + problem + ")");
                }
            }
        }
        if (broken == 0) {
            passed++;
        }
        System.out.println((broken == 0 ? "ok           " : "FAILED       ") + links + " links in " + pages.size() + " Markdown files");
    }

    /** The anchors GitHub generates for the headings of a page. */
    private static Set<String> anchors(Path page) {
        Set<String> anchors = new HashSet<>();
        Map<String, Integer> seen = new HashMap<>();
        boolean insideFence = false;
        for (String line : read(page).split("\n")) {
            if (line.stripLeading().startsWith("```")) {
                insideFence = !insideFence;
                continue;
            }
            Matcher heading = HEADING.matcher(line);
            if (insideFence || !heading.matches()) {
                continue;
            }
            String anchor = heading.group(1).strip().toLowerCase()
                    .replaceAll("[^\\p{L}\\p{N}_\\- ]", "").replace(' ', '-');
            int repeats = seen.merge(anchor, 1, Integer::sum) - 1;
            anchors.add(repeats == 0 ? anchor : anchor + "-" + repeats);
        }
        return anchors;
    }

    // ---------------------------------------------------------------- small helpers

    private static String read(Path file) {
        try {
            return Files.readString(file, StandardCharsets.UTF_8).replace("\r\n", "\n");
        } catch (IOException failure) {
            throw new UncheckedIOException(failure);
        }
    }

    /** Line endings and trailing blanks never count as a difference. */
    private static String normalise(String text) {
        return text.replace("\r\n", "\n").lines().map(String::stripTrailing)
                .reduce((first, second) -> first + "\n" + second).orElse("").strip();
    }

    /**
     * The lessons print paths with a slash. On Windows the same program prints them with a
     * backslash, as unit 33 says, and that alone is not a difference.
     */
    private static boolean same(String expected, String actual) {
        return expected.equals(actual)
                || File.separatorChar == '\\' && expected.equals(actual.replace('\\', '/'));
    }

    private static String difference(String expected, String actual) {
        String[] wanted = expected.split("\n", -1);
        String[] printed = actual.split("\n", -1);
        for (int i = 0; i < Math.max(wanted.length, printed.length); i++) {
            String want = i < wanted.length ? wanted[i] : "<no more lines>";
            String got = i < printed.length ? printed[i] : "<no more lines>";
            if (!want.equals(got)) {
                return "      line " + (i + 1) + "\n      lesson:  " + want + "\n      program: " + got;
            }
        }
        return "";
    }

    private static String indent(String text) {
        return text.lines().limit(12).map(line -> "      " + line).reduce((a, b) -> a + "\n" + b).orElse("");
    }

    private static void copyTree(Path from, Path to) throws IOException {
        try (Stream<Path> files = Files.walk(from)) {
            for (Path source : files.toList()) {
                Path target = to.resolve(from.relativize(source).toString());
                if (Files.isDirectory(source)) {
                    Files.createDirectories(target);
                } else {
                    Files.copy(source, target);
                }
            }
        }
    }

    private static void deleteTree(Path directory) {
        try (Stream<Path> files = Files.walk(directory)) {
            files.sorted(Comparator.reverseOrder()).forEach(file -> file.toFile().delete());
        } catch (IOException ignored) {
            // a temporary directory that cannot be removed does not change the result
        }
    }
}
