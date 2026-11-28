import java.util.ArrayList;
import java.util.List;
import java.util.function.IntSupplier;
import java.util.function.Supplier;

/** Shows which variables a lambda may use from the code around it. */
public class Capture {
    private int counter = 0;
    private static int created = 0;
    private final String name;

    Capture(String name) {
        this.name = name;
        created++;
    }

    IntSupplier next() {
        return () -> ++counter;
    }

    Supplier<String> describe() {
        return () -> this.name + " " + toString().startsWith("Capture") + " " + created;
    }

    public static void main(String[] args) {
        int minimum = 1000;
        String prefix = "over ";
        Supplier<String> text = () -> prefix + minimum;
        System.out.println(text.get());

        Capture capture = new Capture("desk");
        IntSupplier next = capture.next();
        System.out.println(next.getAsInt() + " " + next.getAsInt() + " " + capture.counter + " "
                + capture.describe().get());

        List<String> log = new ArrayList<>();
        int[] calls = {0};
        Runnable record = () -> {
            log.add("called");
            calls[0]++;
        };
        record.run();
        record.run();
        System.out.println(log + " " + calls[0]);

        List<Supplier<Integer>> suppliers = new ArrayList<>();
        for (int index = 0; index < 3; index++) {
            int copy = index;
            suppliers.add(() -> copy * 10);
        }
        for (String word : List.of("a", "b")) {
            suppliers.add(() -> word.length());
        }
        StringBuilder results = new StringBuilder();
        for (Supplier<Integer> supplier : suppliers) {
            results.append(supplier.get()).append(' ');
        }
        System.out.println(results.toString().strip());
    }
}
