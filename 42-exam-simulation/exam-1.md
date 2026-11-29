[Index](../README.md) | [Unit 42](unit-42.md) | [Answers](exam-1-answers.md)

# Mock Exam 1

50 questions, 120 minutes, 68 percent to pass: 34 correct answers. Read the [rules](unit-42.md#how-to-sit-a-mock-exam) first, start the timer, and do not open the answers before the time is over. Where a question says "Choose two" or "Choose three", exactly that many options are right, and the question counts only if all of them are chosen and no other. Unless a question shows otherwise, the code is in a class with the needed imports.

### Question 1

Choose two. The module has one package, `shop.mail`, with three public classes that implement `shop.api.Sender` and have public constructors without parameters. Which directives do not compile?

```java
module shop.mail {
    requires shop.api;
    requires transitive java.logging;
    provides shop.api.Sender with shop.mail.MailSender, shop.mail.BulkSender;
    provides shop.api.Sender with shop.mail.TestSender;
    exports shop.mail.internal;
    uses shop.api.Sender;
}
```

- [ ] A. `requires transitive java.logging;`
- [ ] B. `provides shop.api.Sender with shop.mail.MailSender, shop.mail.BulkSender;`
- [ ] C. `provides shop.api.Sender with shop.mail.TestSender;`
- [ ] D. `exports shop.mail.internal;`
- [ ] E. `uses shop.api.Sender;`

### Question 2

What does this code print?

```java
public class Q02 {
    public static void main(String[] args) {
        String block = """
              KB-21
            Keyboard \
            black
              """;
        String[] lines = block.split("\n");
        System.out.println(lines.length + ":" + lines[0].length() + ":" + lines[1].length() + ":"
                + block.endsWith("\n"));
    }
}
```

- [ ] A. `3:5:8:true`
- [ ] B. `3:7:9:true`
- [ ] C. `2:5:14:true`
- [ ] D. `2:7:14:true`
- [ ] E. `2:7:14:false`

### Question 3

Choose two. Which `catch` clauses compile in place of the comment? The class shown has one method for each option.

```java
static void load() throws java.io.FileNotFoundException {
}

static void run() {
    try {
        load();
    } /* catch clause here */ {
        System.out.println("failed");
    }
}
```

- [ ] A. `catch (java.io.EOFException e)`
- [ ] B. `catch (FileNotFoundException | IllegalStateException e)`
- [ ] C. `catch (java.sql.SQLException e)`
- [ ] D. `catch (Exception e)`
- [ ] E. `catch (RuntimeException e)`

### Question 4

What does this code print?

```java
public class Q04 {
    enum Size {
        SMALL(1), LARGE(3) {
            @Override
            int boxes() {
                return super.boxes() * 2;
            }
        };

        private final int units;

        Size(int units) {
            this.units = units;
            System.out.print(name().charAt(0));
        }

        int boxes() {
            return units;
        }
    }

    public static void main(String[] args) {
        System.out.print("-");
        Size size = Size.valueOf("LARGE");
        System.out.println(size.boxes() + " " + size.ordinal() + " " + (size.getClass() == Size.class));
    }
}
```

- [ ] A. `SL-6 1 false`
- [ ] B. `-L6 1 false`
- [ ] C. `-SL6 1 false`
- [ ] D. `-SL3 1 true`
- [ ] E. `-SL6 2 false`

### Question 5

What does this code print?

```java
import java.time.LocalDate;
import java.time.Period;

public class Q05 {
    public static void main(String[] args) {
        LocalDate date = LocalDate.of(2024, 2, 29);
        LocalDate next = date.plusYears(1);
        date.plusDays(1);
        Period back = Period.between(next, date);
        System.out.println(next + " " + date + " " + back.isNegative() + " " + back.getYears());
    }
}
```

- [ ] A. `2025-03-01 2024-02-29 true -1`
- [ ] B. `2025-02-28 2024-03-01 true 0`
- [ ] C. `2025-02-28 2024-02-29 false 0`
- [ ] D. `2025-02-28 2024-02-29 true -1`
- [ ] E. `2025-02-28 2024-02-29 true 0`

### Question 6

Choose two. Given the three declarations, which statements compile? `r` is a variable of type `Result`. The class shown contains all five.

```java
sealed interface Result permits Ok, Problem {}
record Ok(int value) implements Result {}
final class Problem implements Result {}
```

- [ ] A. `if (r instanceof Ok(int n) && n > 0) System.out.println(n);`
- [ ] B. `if (r instanceof Ok(int n) || n > 0) System.out.println(n);`
- [ ] C. `var c = switch (r) { case Ok(int n) -> "" + n; case Problem p -> "bad"; };`
- [ ] D. `var d = switch (r) { case Result x -> "any"; case Ok o -> "ok"; };`
- [ ] E. `var e = switch (r) { case Ok(String s) -> s; default -> "none"; };`

### Question 7

`shop.model` exports the package `shop.model` with the class `Price`; `shop.tax` exports the package `shop.tax` with the class `Rate`. What is the result of compiling these modules?

```java
module shop.pricing {
    requires transitive shop.model;
    requires shop.tax;
    exports shop.pricing;
}
```

```java
module shop.app {
    requires shop.pricing;
}
```

```java
package shop.app;

import shop.model.Price;
import shop.pricing.Calculator;
import shop.tax.Rate;

public class Main {
    public static void main(String[] args) {
        Price price = Calculator.price();
        Rate rate = Calculator.rate();
        System.out.println(price + " " + rate);
    }
}
```

- [ ] A. It compiles and prints `Price[cents=500] Rate[percent=19]`.
- [ ] B. It does not compile, because of `import shop.model.Price;`.
- [ ] C. It does not compile, because of `import shop.tax.Rate;`.
- [ ] D. It does not compile, because of both imports.
- [ ] E. It does not compile, because `shop.pricing` returns types of other modules from an exported class.

### Question 8

What does this code print?

```java
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;

public class Q08 {
    static class Base {
        String label = "base";

        Base() {
            System.out.print("B");
        }
    }

    static class Item extends Base implements Serializable {
        private static final long serialVersionUID = 1L;
        static int version = 1;
        String sku = "KB";
        transient int count = 4;

        Item() {
            System.out.print("I");
        }
    }

    public static void main(String[] args) throws Exception {
        Item item = new Item();
        item.label = "changed";
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(bytes)) {
            out.writeObject(item);
        }
        Item.version = 2;
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(bytes.toByteArray()))) {
            Item copy = (Item) in.readObject();
            System.out.println(" " + copy.sku + " " + copy.count + " " + copy.label + " " + Item.version);
        }
    }
}
```

- [ ] A. `BIBI KB 4 changed 1`
- [ ] B. `BI KB 0 changed 2`
- [ ] C. `BIB KB 4 base 2`
- [ ] D. `BIB KB 0 base 1`
- [ ] E. `BIB KB 0 base 2`

### Question 9

Choose two. Which declarations compile? The class shown contains all five.

```java
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

public class Q09 {
    public static void main(String[] args) {
        BiFunction<String, String, Integer> a = String::compareTo;
        BiFunction<String, String, Integer> b = String::length;
        Predicate<String> c = String::length;
        Function<String, Integer> d = Integer::parseInt;
        Supplier<String> e = String::toUpperCase;
        System.out.println(a.apply("a", "b") + d.apply("4"));
    }
}
```

- [ ] A. `BiFunction<String, String, Integer> a = String::compareTo;`
- [ ] B. `BiFunction<String, String, Integer> b = String::length;`
- [ ] C. `Predicate<String> c = String::length;`
- [ ] D. `Function<String, Integer> d = Integer::parseInt;`
- [ ] E. `Supplier<String> e = String::toUpperCase;`

### Question 10

Choose two. Which statements compile in place of the comment? The class shown has one method for each option.

```java
int factor = 2;
List<Integer> seen = new ArrayList<>();
// here
```

- [ ] A. `IntUnaryOperator op = x -> x * factor++;`
- [ ] B. `IntUnaryOperator op = x -> { seen.add(x); return x * factor; };`
- [ ] C. `IntUnaryOperator op = x -> { int f = factor; f++; return x * f; };`
- [ ] D. `IntUnaryOperator op = x -> x * factor; factor = 3;`
- [ ] E. `IntUnaryOperator op = x -> { factor = x; return x; };`

### Question 11

What does this code print?

```java
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

public class Q11 {
    static class Tag {
        String name;

        Tag(String name) {
            this.name = name;
        }

        @Override
        public boolean equals(Object other) {
            return other instanceof Tag tag && name.equals(tag.name);
        }

        @Override
        public int hashCode() {
            return Objects.hash(name);
        }
    }

    public static void main(String[] args) {
        Set<Tag> tags = new HashSet<>();
        Tag tag = new Tag("new");
        tags.add(tag);
        tag.name = "sale";
        System.out.println(tags.contains(tag) + " " + tags.contains(new Tag("new")) + " " + tags.size());
    }
}
```

- [ ] A. `true true 1`
- [ ] B. `true false 1`
- [ ] C. `false true 1`
- [ ] D. `false false 0`
- [ ] E. `false false 1`

### Question 12

Choose three. Which lines compile in place of the comment? The class shown has all five.

```java
List<? extends Number> source = List.of(1, 2.0);
List<? super Integer> target = new ArrayList<Number>();
// here
```

- [ ] A. `Number a = source.get(0);`
- [ ] B. `source.add(3);`
- [ ] C. `target.add(3);`
- [ ] D. `Integer d = target.get(0);`
- [ ] E. `Object e = target.get(0);`

### Question 13

What does this code print?

```java
public class Q13 {
    static String price(long value) {
        return "long";
    }

    static String price(Integer value) {
        return "Integer";
    }

    static String price(int... value) {
        return "varargs";
    }

    public static void main(String[] args) {
        short s = 4;
        System.out.println(price(s) + " " + price(4) + " " + price(Integer.valueOf(4)) + " " + price());
    }
}
```

- [ ] A. `long long Integer varargs`
- [ ] B. `long Integer Integer varargs`
- [ ] C. `varargs Integer Integer varargs`
- [ ] D. `Integer Integer Integer varargs`
- [ ] E. It does not compile, because `price(4)` is ambiguous.

### Question 14

What does this code print?

```java
public class Q14 {
    public static void main(String[] args) {
        int count = 0;
        outer:
        for (int row = 0; row < 4; row++) {
            for (int column = 0; column < 4; column++) {
                if (column == row) {
                    continue outer;
                }
                if (row == 3) {
                    break outer;
                }
                count++;
            }
        }
        System.out.println(count);
    }
}
```

- [ ] A. `1`
- [ ] B. `3`
- [ ] C. `4`
- [ ] D. `6`
- [ ] E. `12`

### Question 15

What does this code print?

```java
public class Q15 {
    static class Door implements AutoCloseable {
        private final String name;

        Door(String name) {
            this.name = name;
        }

        @Override
        public void close() {
            System.out.print(name);
            throw new IllegalStateException(name);
        }
    }

    public static void main(String[] args) {
        try (Door a = new Door("A"); Door b = new Door("B")) {
            System.out.print("T");
            throw new RuntimeException("X");
        } catch (RuntimeException e) {
            System.out.print(e.getMessage());
            for (Throwable suppressed : e.getSuppressed()) {
                System.out.print(suppressed.getMessage());
            }
        } finally {
            System.out.println("F");
        }
    }
}
```

- [ ] A. `TABXABF`
- [ ] B. `TBAXBAF`
- [ ] C. `TXBABAF`
- [ ] D. `TBAAF`
- [ ] E. `TBAXF`

### Question 16

Choose three. Which expressions are `true` on Linux or macOS? The class shown prints them in order.

```java
import java.nio.file.Path;

public class Q16 {
    public static void main(String[] args) {
        Path file = Path.of("data/app.txt");
        boolean a = Path.of("/data/../logs/./app.txt").normalize().equals(Path.of("/logs/app.txt"));
        boolean b = Path.of("/data").resolve("/logs").equals(Path.of("/data/logs"));
        boolean c = Path.of("/data/a").relativize(Path.of("/data/b/c")).equals(Path.of("../b/c"));
        boolean d = file.getParent().getFileName().toString().equals("data");
        boolean e = file.getRoot() != null || file.startsWith("app.txt");
        System.out.println(a + " " + b + " " + c + " " + d + " " + e);
    }
}
```

- [ ] A. `Path.of("/data/../logs/./app.txt").normalize().equals(Path.of("/logs/app.txt"))`
- [ ] B. `Path.of("/data").resolve("/logs").equals(Path.of("/data/logs"))`
- [ ] C. `Path.of("/data/a").relativize(Path.of("/data/b/c")).equals(Path.of("../b/c"))`
- [ ] D. `file.getParent().getFileName().toString().equals("data")`
- [ ] E. `file.getRoot() != null || file.startsWith("app.txt")`

### Question 17

What does this code print?

```java
import java.util.Map;
import java.util.TreeMap;

public class Q17 {
    public static void main(String[] args) {
        Map<String, Integer> stock = new TreeMap<>();
        stock.put("KB", 2);
        stock.put("MS", null);
        stock.putIfAbsent("MS", 5);
        stock.merge("KB", 3, Integer::sum);
        stock.merge("HD", 3, Integer::sum);
        stock.computeIfPresent("XX", (key, value) -> value + 1);
        stock.compute("KB", (key, value) -> value > 4 ? null : value);
        System.out.println(stock + " " + stock.getOrDefault("KB", -1));
    }
}
```

- [ ] A. `{HD=3, KB=5, MS=null} 5`
- [ ] B. `{HD=3, KB=5, MS=5} 5`
- [ ] C. `{HD=3, MS=5} -1`
- [ ] D. `{HD=3, MS=5, XX=1} -1`
- [ ] E. A `NullPointerException` is thrown by `merge("HD", ...)`.

### Question 18

What does this code print?

```java
import java.util.ArrayList;
import java.util.ConcurrentModificationException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

public class Q18 {
    public static void main(String[] args) {
        List<String> copying = new CopyOnWriteArrayList<>(List.of("a", "b"));
        for (String item : copying) {
            copying.add(item.toUpperCase());
        }
        List<String> plain = new ArrayList<>(List.of("a", "b"));
        String result = "ok";
        try {
            for (String item : plain) {
                plain.add(item.toUpperCase());
            }
        } catch (ConcurrentModificationException e) {
            result = "CME";
        }
        Map<String, Integer> hits = new ConcurrentHashMap<>();
        hits.merge("k", 1, Integer::sum);
        hits.merge("k", 1, Integer::sum);
        System.out.println(copying + " " + result + " " + plain.size() + " " + hits);
    }
}
```

- [ ] A. `[a, b, A, B] CME 3 {k=2}`
- [ ] B. `[a, b, A, B] ok 4 {k=2}`
- [ ] C. `[a, b] CME 3 {k=2}`
- [ ] D. `[a, b, A, B] CME 2 {k=2}`
- [ ] E. The program never ends, because the first loop keeps adding elements.

### Question 19

Choose two. Which types in place of `TYPE` let the declaration compile? The class shown has one declaration for each option.

```java
TYPE value = switch (3) {
    case 1 -> 10;
    case 2 -> 20L;
    default -> null;
};
```

- [ ] A. `long`
- [ ] B. `Long`
- [ ] C. `Number`
- [ ] D. `Object`
- [ ] E. `Integer`

### Question 20

What is the result?

```java
public class Q20 {
    record Item(String sku, int count) {
        Item {
            sku = sku.strip();
            if (count < 1) {
                throw new IllegalArgumentException("count");
            }
        }

        Item(String sku) {
            this(sku, 1);
        }
    }

    public static void main(String[] args) {
        Item item = new Item(" X ");
        System.out.println("[" + item.sku() + "]" + item.count() + item.equals(new Item("X", 1)));
    }
}
```

- [ ] A. `[ X ]1false`
- [ ] B. `[X]1false`
- [ ] C. It does not compile, because a compact constructor may not assign to its parameters.
- [ ] D. `[X]1true`
- [ ] E. It does not compile, because a record may have one constructor only.

### Question 21

What does this code print?

```java
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class Q21 {
    public static void main(String[] args) throws Exception {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        Future<String> ok = executor.submit(() -> "done");
        Future<String> bad = executor.submit(() -> {
            throw new IllegalStateException("boom");
        });
        Future<?> plain = executor.submit(() -> System.out.print(""));
        String text = ok.get();
        try {
            text += " " + bad.get();
        } catch (ExecutionException e) {
            text += " " + e.getCause().getMessage();
        }
        executor.shutdown();
        System.out.println(text + " " + plain.get() + " " + executor.isShutdown());
    }
}
```

- [ ] A. `done null null true`
- [ ] B. `done boom null true`
- [ ] C. `done`, then an uncaught `IllegalStateException`
- [ ] D. `done boom`, then a `RejectedExecutionException`
- [ ] E. Nothing; `submit` of the second task throws `IllegalStateException` in `main`.

### Question 22

What does this code print?

```java
public class Q22 {
    static class Base {
        Base() {
            print();
        }

        void print() {
            System.out.print("B");
        }
    }

    static class Derived extends Base {
        int value = 7;

        @Override
        void print() {
            System.out.print(value);
        }
    }

    public static void main(String[] args) {
        new Derived().print();
        System.out.println();
    }
}
```

- [ ] A. `07`
- [ ] B. `B7`
- [ ] C. `77`
- [ ] D. `7`
- [ ] E. A `NullPointerException` is thrown.

### Question 23

Choose two. `Store.properties` contains `hello=Hello`, `tax=Tax` and `bye=Bye`. `Store_fr.properties` contains `hello=Bonjour`. There are no other bundle files. Which expressions are `true`? The class shown prints them in order.

```java
import java.util.Locale;
import java.util.MissingResourceException;
import java.util.ResourceBundle;

public class Q23 {
    static boolean missing(Locale locale) {
        try {
            ResourceBundle.getBundle("Store", locale);
            return false;
        } catch (MissingResourceException e) {
            return true;
        }
    }

    public static void main(String[] args) {
        Locale.setDefault(Locale.US);
        ResourceBundle bundle = ResourceBundle.getBundle("Store", Locale.CANADA_FRENCH);
        boolean a = bundle.getString("hello").equals("Bonjour");
        boolean b = !bundle.containsKey("tax");
        boolean c = bundle.getLocale().equals(Locale.CANADA_FRENCH);
        boolean d = missing(Locale.GERMANY);
        boolean e = bundle.getString("bye").equals("Bye") && bundle.keySet().size() == 3;
        System.out.println(a + " " + b + " " + c + " " + d + " " + e);
    }
}
```

- [ ] A. `bundle.getString("hello").equals("Bonjour")`
- [ ] B. `!bundle.containsKey("tax")`
- [ ] C. `bundle.getLocale().equals(Locale.CANADA_FRENCH)`
- [ ] D. `missing(Locale.GERMANY)` is `true`, where `missing` reports a `MissingResourceException` from `getBundle`
- [ ] E. `bundle.getString("bye").equals("Bye") && bundle.keySet().size() == 3`

### Question 24

What does this code print?

```java
public class Q24 {
    private int stock = 5;

    class Shelf {
        int stock = 3;

        int total(int stock) {
            return stock + this.stock + Q24.this.stock;
        }
    }

    static class Label {
        String text() {
            return "label";
        }
    }

    public static void main(String[] args) {
        Q24 store = new Q24();
        Q24.Shelf shelf = store.new Shelf();
        Label label = new Label() {
            @Override
            String text() {
                return "sale";
            }
        };
        System.out.println(shelf.total(1) + " " + label.text() + " " + label.getClass().getSimpleName().isEmpty());
    }
}
```

- [ ] A. `3 sale true`
- [ ] B. `9 label true`
- [ ] C. `9 sale false`
- [ ] D. `9 sale true`
- [ ] E. It does not compile, because `store.new Shelf()` is not legal syntax.

### Question 25

Choose two. Which expressions are `true`? The class shown prints them in order.

```java
import java.text.NumberFormat;
import java.text.ParseException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class Q25 {
    public static void main(String[] args) throws ParseException {
        boolean a = NumberFormat.getInstance(Locale.US).format(1234.5).equals("1,234.5");
        boolean b = NumberFormat.getPercentInstance(Locale.US).format(0.256).equals("25.6%");
        boolean c = String.format(Locale.GERMANY, "%,.2f", 1234.5).equals("1.234,50");
        boolean d = NumberFormat.getInstance(Locale.GERMANY).parse("1.5").doubleValue() == 1.5;
        boolean e = DateTimeFormatter.ofPattern("MMMM d", Locale.US).format(LocalDate.of(2025, 3, 9)).equals("Mar 9");
        System.out.println(a + " " + b + " " + c + " " + d + " " + e);
    }
}
```

- [ ] A. `NumberFormat.getInstance(Locale.US).format(1234.5).equals("1,234.5")`
- [ ] B. `NumberFormat.getPercentInstance(Locale.US).format(0.256).equals("25.6%")`
- [ ] C. `String.format(Locale.GERMANY, "%,.2f", 1234.5).equals("1.234,50")`
- [ ] D. `NumberFormat.getInstance(Locale.GERMANY).parse("1.5").doubleValue() == 1.5`
- [ ] E. `DateTimeFormatter.ofPattern("MMMM d", Locale.US).format(LocalDate.of(2025, 3, 9)).equals("Mar 9")`

### Question 26

What is the result?

```java
import java.io.IOException;

public class Q26 {
    static class StockException extends Exception {
        StockException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    static class Store {
        void load() throws IOException {
            throw new IOException("disk");
        }
    }

    static class Cache extends Store {
        @Override
        void load() throws StockException {
            try {
                super.load();
            } catch (IOException e) {
                throw new StockException("cache", e);
            }
        }
    }

    public static void main(String[] args) throws Exception {
        new Cache().load();
    }
}
```

- [ ] A. It does not compile, because of the `throws` clause of `Cache.load`.
- [ ] B. It does not compile, because a custom exception must extend `RuntimeException`.
- [ ] C. A `StockException` is thrown, with the `IOException` as its cause.
- [ ] D. An `IOException` is thrown.
- [ ] E. It does not compile, because `main` declares `throws Exception`.

### Question 27

`Price` is a public class in the package `shop.model` with a private field `cents`. What does the program print?

```java
module shop.api {
    exports shop.model to shop.app;
    opens shop.model to shop.mapper;
}
```

```java
module shop.app {
    requires shop.api;
}
```

```java
package shop.app;

import java.lang.reflect.Field;
import java.lang.reflect.InaccessibleObjectException;
import shop.model.Price;

public class Main {
    public static void main(String[] args) throws ReflectiveOperationException {
        Module api = Price.class.getModule();
        Module app = Main.class.getModule();
        System.out.print(api.isExported("shop.model") + " " + api.isExported("shop.model", app) + " "
                + api.isOpen("shop.model", app) + " ");
        Field cents = Price.class.getDeclaredField("cents");
        try {
            cents.setAccessible(true);
            System.out.println(cents.getInt(new Price()));
        } catch (InaccessibleObjectException e) {
            System.out.println("refused");
        }
    }
}
```

- [ ] A. `false true false refused`
- [ ] B. `true true false refused`
- [ ] C. `false true true 5`
- [ ] D. `false true false 5`
- [ ] E. It does not compile, because one package cannot be both exported and opened.

### Question 28

What does this code print?

```java
import java.util.TreeMap;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Q28 {
    record Order(String id, int total) {
    }

    public static void main(String[] args) {
        var totals = Stream.of(new Order("B", 200), new Order("A", 100), new Order("A", 300))
                .collect(Collectors.toMap(Order::id, Order::total, Integer::sum, TreeMap::new));
        var entry = totals.firstEntry();
        var text = switch (entry.getValue()) {
            case Integer value when value > 300 -> entry.getKey() + ":high";
            default -> entry.getKey() + ":" + entry.getValue();
        };
        System.out.println(text + " " + totals.size());
    }
}
```

- [ ] A. `A:high 2`
- [ ] B. `A:400 2`
- [ ] C. `B:200 2`
- [ ] D. `A:100 3`
- [ ] E. An `IllegalStateException` is thrown, because of the duplicate key.

### Question 29

What does this code print?

```java
public class Q29 {
    static class Counter {
        static int created = start("s");
        int id = start("i");

        static {
            System.out.print("S");
        }

        {
            System.out.print("I");
        }

        Counter() {
            System.out.print("C");
        }

        static int start(String text) {
            System.out.print(text);
            return 1;
        }
    }

    public static void main(String[] args) {
        System.out.print("m");
        new Counter();
        new Counter();
        System.out.println();
    }
}
```

- [ ] A. `sSmiICiIC`
- [ ] B. `msSiICsSiIC`
- [ ] C. `msSCiICiI`
- [ ] D. `msSiICiIC`
- [ ] E. `mSsIiCIiC`

### Question 30

What does this code print?

```java
import java.util.ArrayList;
import java.util.List;

public class Q30 {
    record Order(String id, List<String> lines) {
        Order {
            lines = List.copyOf(lines);
        }
    }

    record Basket(String id, List<String> lines) {
    }

    public static void main(String[] args) {
        List<String> lines = new ArrayList<>(List.of("KB"));
        Order order = new Order("O-1", lines);
        Basket basket = new Basket("B-1", lines);
        lines.add("MS");
        String result = order.lines().size() + " " + basket.lines().size();
        try {
            order.lines().add("HD");
        } catch (UnsupportedOperationException e) {
            result += " fixed";
        }
        System.out.println(result);
    }
}
```

- [ ] A. `2 2 fixed`
- [ ] B. `1 2 fixed`
- [ ] C. `1 1 fixed`
- [ ] D. `1 2`
- [ ] E. `2 2`

### Question 31

What does this code print?

```java
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Q31 {
    public static void main(String[] args) {
        var result = Stream.of("bear", "ant", "cat", "ant")
                .collect(Collectors.groupingBy(
                        String::length,
                        TreeMap::new,
                        Collectors.mapping(text -> text.toUpperCase().charAt(0), Collectors.toCollection(TreeSet::new))));
        System.out.println(result);
    }
}
```

- [ ] A. `{3=[ant, cat, ant], 4=[bear]}`
- [ ] B. `{4=[B], 3=[A, C]}`
- [ ] C. `{3=[A, C, A], 4=[B]}`
- [ ] D. `{3=[A, C], 4=[B]}`
- [ ] E. It does not compile, because `groupingBy` cannot take three arguments.

### Question 32

What does this code print?

```java
public class Q32 {
    public static void main(String[] args) {
        Integer a = 127, b = 127;
        Integer c = 128, d = 128;
        long rounded = Math.round(-2.5);
        double half = 7 / 2 * 2.0;
        char next = 'a' + 1;
        System.out.println((a == b) + " " + (c == d) + " " + c.equals(d) + " " + rounded + " " + half + " " + next);
    }
}
```

- [ ] A. `true false true -2 6.0 b`
- [ ] B. `true true true -2 6.0 b`
- [ ] C. `true false true -3 6.0 b`
- [ ] D. `true false true -2 7.0 b`
- [ ] E. `true false true -2 6.0 98`

### Question 33

Choose two. Which declarations compile inside a method? The class shown contains all five; decide for each line alone.

```java
public class Q33 {
    public static void main(String[] args) {
        var first = null;
        var second = new int[] {1, 2};
        var third = {1, 2};
        var fourth = (String) null;
        var fifth;
        fifth = 5;
        System.out.println(second.length + " " + fourth);
    }
}
```

- [ ] A. `var first = null;`
- [ ] B. `var second = new int[] {1, 2};`
- [ ] C. `var third = {1, 2};`
- [ ] D. `var fourth = (String) null;`
- [ ] E. `var fifth;` followed by `fifth = 5;`

### Question 34

What does this code print?

```java
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public class Q34 {
    public static void main(String[] args) {
        int lengths = Stream.of("kb", "mouse", "hd").reduce(0, (sum, word) -> sum + word.length(), Integer::sum);
        Map<Boolean, List<Integer>> parts = IntStream.rangeClosed(1, 5).boxed()
                .collect(Collectors.partitioningBy(number -> number > 5));
        double average = IntStream.of().average().orElse(-1);
        System.out.println(lengths + " " + parts + " " + average);
    }
}
```

- [ ] A. `9 {false=[1, 2, 3, 4, 5]} -1.0`
- [ ] B. `9 {true=[], false=[1, 2, 3, 4, 5]} -1.0`
- [ ] C. `9 {false=[1, 2, 3, 4, 5], true=[]} 0.0`
- [ ] D. `0 {false=[1, 2, 3, 4, 5], true=[]} -1.0`
- [ ] E. `9 {false=[1, 2, 3, 4, 5], true=[]} -1.0`

### Question 35

What does this code print?

```java
import java.util.Comparator;
import java.util.Set;
import java.util.TreeSet;

public class Q35 {
    public static void main(String[] args) {
        Set<String> set = new TreeSet<>(Comparator.comparingInt(String::length));
        set.add("AA");
        set.add("BB");
        set.add("C");
        System.out.println(set + " " + set.size() + " " + set.contains("DD") + " " + set.contains("c"));
    }
}
```

- [ ] A. `[AA, BB, C] 3 false false`
- [ ] B. `[C, AA, BB] 3 false false`
- [ ] C. `[C, BB] 2 true true`
- [ ] D. `[C, AA] 2 false false`
- [ ] E. `[C, AA] 2 true true`

### Question 36

What does this code print?

```java
public class Q36 {
    static String grade(int points) {
        String text = "";
        switch (points / 10) {
            case 10:
            case 9:
                text += "A";
            case 8:
                text += "B";
                break;
            case 7:
                text += "C";
            default:
                text += "F";
        }
        return text;
    }

    public static void main(String[] args) {
        System.out.println(grade(100) + " " + grade(85) + " " + grade(71) + " " + grade(20));
    }
}
```

- [ ] A. `A B C F`
- [ ] B. `AB B C F`
- [ ] C. `AB B CF F`
- [ ] D. `ABCF B CF F`
- [ ] E. `AB B CF` and then nothing for 20

### Question 37

What does this code print?

```java
import java.util.stream.Stream;

public class Q37 {
    public static void main(String[] args) {
        Stream<Integer> stream = Stream.of(3, 1, 2, 1)
                .distinct()
                .sorted()
                .peek(System.out::print);
        System.out.print("A");
        long count = stream.limit(2).count();
        System.out.println(":" + count);
    }
}
```

- [ ] A. `12A:2`
- [ ] B. `A12:2`
- [ ] C. `A:2`
- [ ] D. `A123:2`
- [ ] E. An `IllegalStateException` is thrown, because the stream is used twice.

### Question 38

What does this code print?

```java
import java.util.ArrayDeque;
import java.util.Deque;

public class Q38 {
    public static void main(String[] args) {
        Deque<Integer> deque = new ArrayDeque<>();
        deque.offerFirst(2);
        deque.push(1);
        deque.offerLast(3);
        deque.add(4);
        System.out.println(deque.removeLast() + ":" + deque.pop() + ":" + deque.peek() + ":" + deque.pollLast() + ":" + deque);
    }
}
```

- [ ] A. `4:1:2:3:[2]`
- [ ] B. `4:2:1:3:[1]`
- [ ] C. `3:1:2:4:[2]`
- [ ] D. `4:1:2:3:[]`
- [ ] E. `4:1:1:3:[2]`

### Question 39

What does this code print?

```java
public class Q39 {
    public static void main(String[] args) {
        var x = 1;
        x += (x = 4) * (x++ + 2);
        System.out.println(x);
    }
}
```

- [ ] A. `13`
- [ ] B. `24`
- [ ] C. `25`
- [ ] D. `29`
- [ ] E. The code does not compile.

### Question 40

Choose two. Two threads each call `increment()` 10,000 times on one shared object. Which versions of the class always end with a count of 20,000?

```java
// A
class Counter {
    private volatile int count;
    void increment() { count++; }
}

// B
class Counter {
    private int count;
    synchronized void increment() { count++; }
}

// C
class Counter {
    private final AtomicInteger count = new AtomicInteger();
    void increment() { count.incrementAndGet(); }
}

// D
class Counter {
    private int count;
    void increment() { synchronized (new Object()) { count++; } }
}

// E
class Counter {
    private final int[] count = new int[1];
    void increment() { count[0]++; }
}
```

- [ ] A. Version A, with a `volatile` field
- [ ] B. Version B, with a `synchronized` method
- [ ] C. Version C, with an `AtomicInteger`
- [ ] D. Version D, synchronizing on `new Object()`
- [ ] E. Version E, with an array

### Question 41

What does this code print?

```java
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class Q41 {
    public static void main(String[] args) throws Exception {
        List<Callable<String>> tasks = List.of(
                () -> { Thread.sleep(50); return "a"; },
                () -> "b",
                () -> Thread.currentThread().isVirtual() ? "v" : "p");
        ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor();
        StringBuilder text = new StringBuilder();
        try (executor) {
            for (Future<String> future : executor.invokeAll(tasks)) {
                text.append(future.get());
            }
        }
        System.out.println(text + " " + executor.isTerminated() + " " + Thread.currentThread().isVirtual());
    }
}
```

- [ ] A. `bva true false`
- [ ] B. `abp true false`
- [ ] C. `abv false false`
- [ ] D. `abv true false`
- [ ] E. `abv true true`

### Question 42

What does this code print?

```java
import java.util.Optional;

public class Q42 {
    public static void main(String[] args) {
        Optional<String> value = Optional.of("  ")
                .filter(text -> !text.isBlank())
                .or(() -> Optional.of("fallback"));
        Optional<Integer> none = Optional.<String>empty().map(String::length);
        System.out.println(value.map(String::length).orElseThrow() + " " + none.isPresent() + " " + none.orElse(-1));
    }
}
```

- [ ] A. `2 false -1`
- [ ] B. `0 false -1`
- [ ] C. `8 false -1`
- [ ] D. `8 true 0`
- [ ] E. A `NoSuchElementException` is thrown.

### Question 43

Choose three. Which interface declarations compile?

```java
public class Q43 {
    interface A { private void x() {} }
    interface B { protected void x(); }
    interface C { static void x() {} }
    interface D { default static void x() {} }
    interface E { private static void x() {} }

    public static void main(String[] args) {
        C.x();
    }
}
```

- [ ] A. `interface A { private void x() {} }`
- [ ] B. `interface B { protected void x(); }`
- [ ] C. `interface C { static void x() {} }`
- [ ] D. `interface D { default static void x() {} }`
- [ ] E. `interface E { private static void x() {} }`

### Question 44

What does this code print?

```java
import java.nio.file.Path;

public class Q44 {
    public static void main(String[] args) {
        Path path = Path.of("orders", "..", "archive", ".", "x.txt");
        Path clean = path.normalize();
        System.out.println(path.getNameCount() + " " + clean.getNameCount() + " " + clean.getName(0) + " "
                + clean.resolveSibling("y.txt").getFileName() + " " + clean.isAbsolute());
    }
}
```

- [ ] A. `5 3 orders y.txt false`
- [ ] B. `5 2 archive y.txt false`
- [ ] C. `3 2 archive y.txt false`
- [ ] D. `5 2 archive x.txt false`
- [ ] E. A `NoSuchFileException` is thrown, because the path does not exist.

### Question 45

What does this code print?

```java
public class Q45 {
    public static void main(String[] args) {
        String a = "shop";
        String b = "sh" + "op";
        String c = "sh";
        c += "op";
        String d = c.intern();
        System.out.println((a == b) + ":" + (a == c) + ":" + (a == d));
    }
}
```

- [ ] A. `true:true:true`
- [ ] B. `true:false:true`
- [ ] C. `false:false:true`
- [ ] D. `true:false:false`
- [ ] E. `false:false:false`

### Question 46

What is the result?

```java
public class Q46 {
    static String describe(Object value) {
        return switch (value) {
            case null -> "nothing";
            case CharSequence text -> "text of " + text.length();
            case String word when word.isEmpty() -> "empty";
            case Integer number when number > 10 -> "big";
            case Integer number -> "small";
            default -> "other";
        };
    }

    public static void main(String[] args) {
        System.out.println(describe("") + ", " + describe(7) + ", " + describe(null));
    }
}
```

- [ ] A. `empty, small, nothing`
- [ ] B. `text of 0, small, nothing`
- [ ] C. A `NullPointerException` is thrown for `describe(null)`.
- [ ] D. It does not compile, because `case null` is not allowed together with `default`.
- [ ] E. It does not compile, because the `String` label can never be reached.

### Question 47

The class `stock.Counter` is packed into `mods/stock-tools-1.4.jar`, a JAR without a module descriptor and without `Automatic-Module-Name` in its manifest. `report.app` is compiled and run with `mods` on the module path. What does it print?

```java
module report.app {
    requires stock.tools;
}
```

```java
package report.app;

import stock.Counter;

public class Main {
    public static void main(String[] args) {
        Module library = Counter.class.getModule();
        System.out.println(library.getName() + " " + library.getDescriptor().isAutomatic() + " "
                + library.isExported("stock") + " " + library.canRead(Main.class.getModule()));
    }
}
```

- [ ] A. Nothing: `report.app` does not compile, because the module `stock.tools` is not found.
- [ ] B. `stock true true true`
- [ ] C. `stock.tools.1.4 true true true`
- [ ] D. `stock.tools true false false`
- [ ] E. `stock.tools true true true`

### Question 48

What does this code print?

```java
import java.util.ArrayList;
import java.util.List;

public class Q48 {
    public static void main(String[] args) {
        List<Integer> values = new ArrayList<>(List.of(1, 2, 3));
        values.remove(1);
        values.remove(Integer.valueOf(3));
        values.remove(Integer.valueOf(7));
        System.out.println(values);
    }
}
```

- [ ] A. `[2]`
- [ ] B. `[2, 3]`
- [ ] C. `[1, 3]`
- [ ] D. `[1]`
- [ ] E. An `IndexOutOfBoundsException` is thrown.

### Question 49

What does this code print?

```java
public class Q49 {
    static int read() {
        int value = 1;
        try {
            return value;
        } finally {
            value = 2;
        }
    }

    @SuppressWarnings("finally")
    static int write() {
        try {
            throw new IllegalStateException();
        } finally {
            return 3;
        }
    }

    public static void main(String[] args) {
        System.out.println(read() + " " + write());
    }
}
```

- [ ] A. `2 3`
- [ ] B. `1`, then an `IllegalStateException`
- [ ] C. `1 3`
- [ ] D. `2`, then an `IllegalStateException`
- [ ] E. It does not compile, because `finally` may not contain `return`.

### Question 50

What does this code print?

```java
public class Q50 {
    static class Parent {
        String label = "P";

        String label() {
            return label;
        }
    }

    static class Child extends Parent {
        String label = "C";

        @Override
        String label() {
            return label;
        }
    }

    public static void main(String[] args) {
        Parent value = new Child();
        System.out.println(value.label + value.label() + ((Child) value).label);
    }
}
```

- [ ] A. `PPC`
- [ ] B. `PCC`
- [ ] C. `CCC`
- [ ] D. `PCP`
- [ ] E. It does not compile, because a subclass may not declare a field with an inherited name.
