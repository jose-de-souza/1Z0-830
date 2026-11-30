[Index](../README.md) | [Unit 42](unit-42.md) | [Answers](exam-2-answers.md)

# Mock Exam 2

50 questions, 120 minutes, 68 percent to pass: 34 correct answers. Read the [rules](unit-42.md#how-to-sit-a-mock-exam) first, start the timer, and do not open the answers before the time is over. Where a question says "Choose two" or "Choose three", exactly that many options are right, and the question counts only if all of them are chosen and no other. Unless a question shows otherwise, the code is in a class with the needed imports.

### Question 1

What does this code print?

```java
import java.util.List;
import java.util.OptionalDouble;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public class Q01 {
    public static void main(String[] args) {
        int sum = IntStream.range(1, 5).sum();
        long odd = IntStream.rangeClosed(1, 5).filter(n -> n % 2 == 1).count();
        OptionalDouble average = IntStream.empty().average();
        double total = Stream.of("a", "bbb").mapToInt(String::length).asDoubleStream().sum();
        List<Integer> boxed = IntStream.of(3, 1).boxed().sorted().toList();
        System.out.println(sum + " " + odd + " " + average.isPresent() + " " + total + " " + boxed);
    }
}
```

- [ ] A. `15 3 false 4.0 [1, 3]`
- [ ] B. `10 2 false 4.0 [1, 3]`
- [ ] C. `10 3 false 4.0 [1, 3]`
- [ ] D. `10 3 true 4.0 [1, 3]`
- [ ] E. `10 3 false 4 [1, 3]`

### Question 2

Choose two. Which declarations compile? The class shown contains all five.

```java
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Q02 {
    public static void main(String[] args) {
        List<Object> a = new ArrayList<String>();
        List<? extends Object> b = new ArrayList<String>();
        List<String>[] c = new List<String>[2];
        Map<String, List<Integer>> d = new HashMap<>();
        List<int> e = new ArrayList<>();
        System.out.println(b.size() + d.size());
    }
}
```

- [ ] A. `List<Object> a = new ArrayList<String>();`
- [ ] B. `List<? extends Object> b = new ArrayList<String>();`
- [ ] C. `List<String>[] c = new List<String>[2];`
- [ ] D. `Map<String, List<Integer>> d = new HashMap<>();`
- [ ] E. `List<int> e = new ArrayList<>();`

### Question 3

Choose three. `Item` and `Offer` are in different packages. Which methods of `Offer` compile?

```java
package store;

public class Item {
    private int cost = 1;
    int stock = 2;
    protected int weight = 3;
    public int price = 4;

    protected Item() {
    }
}
```

```java
package web;

import store.Item;

public class Offer extends Item {
    int a() { return price; }
    int b() { return weight; }
    int c() { return stock; }
    int d(Item other) { return other.weight; }
    int e(Offer other) { return other.weight; }
}
```

- [ ] A. `int a() { return price; }`
- [ ] B. `int b() { return weight; }`
- [ ] C. `int c() { return stock; }`
- [ ] D. `int d(Item other) { return other.weight; }`
- [ ] E. `int e(Offer other) { return other.weight; }`

### Question 4

In the zone Europe/Paris, clocks went forward on 31 March 2024 from 02:00 to 03:00. What does this code print?

```java
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;

public class Q04 {
    public static void main(String[] args) {
        ZoneId zone = ZoneId.of("Europe/Paris");
        ZonedDateTime before = ZonedDateTime.of(LocalDateTime.of(2024, 3, 30, 12, 0), zone);
        ZonedDateTime gap = ZonedDateTime.of(LocalDateTime.of(2024, 3, 31, 2, 30), zone);
        System.out.println(before.plusDays(1).getHour() + " " + before.plusHours(24).getHour() + " "
                + gap.toLocalTime() + " " + gap.getOffset());
    }
}
```

- [ ] A. `12 12 03:30 +02:00`
- [ ] B. `12 13 03:30 +02:00`
- [ ] C. `13 13 03:30 +02:00`
- [ ] D. `12 13 02:30 +01:00`
- [ ] E. `12 13`, then a `DateTimeException` for the time in the gap

### Question 5

What does this code print?

```java
import java.text.MessageFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class Q05 {
    public static void main(String[] args) {
        Locale.setDefault(Locale.US);
        Locale canada = Locale.of("fr", "CA");
        Locale brazil = new Locale.Builder().setLanguage("pt").setRegion("BR").build();
        String message = MessageFormat.format("{1} has {0} items", 3, "KB");
        String date = DateTimeFormatter.ofPattern("dd/MM/yy").format(LocalDate.of(2025, 3, 9));
        System.out.println(canada + " " + brazil.toLanguageTag() + " " + Locale.forLanguageTag("de-DE").getCountry() + " "
                + message + " " + date);
    }
}
```

- [ ] A. `fr-CA pt-BR DE KB has 3 items 09/03/25`
- [ ] B. `fr_CA pt_BR DE KB has 3 items 09/03/25`
- [ ] C. `fr_CA pt-BR DE 3 has KB items 09/03/25`
- [ ] D. `fr_CA pt-BR DE KB has 3 items 9/3/2025`
- [ ] E. `fr_CA pt-BR DE KB has 3 items 09/03/25`

### Question 6

Choose two. Which expressions are `true`? The class shown prints them in order.

```java
import java.util.stream.Stream;

public class Q06 {
    public static void main(String[] args) {
        boolean a = Stream.of(1, 2, 3).allMatch(n -> n > 1);
        boolean b = Stream.<Integer>empty().allMatch(n -> n > 1);
        boolean c = Stream.of(1, 2, 3).noneMatch(n -> n > 2);
        boolean d = Stream.of(3, 1, 2).sorted().findFirst().get() == 1;
        boolean e = Stream.of(1, 2, 3).filter(n -> n > 3).findAny().isPresent();
        System.out.println(a + " " + b + " " + c + " " + d + " " + e);
    }
}
```

- [ ] A. `Stream.of(1, 2, 3).allMatch(n -> n > 1)`
- [ ] B. `Stream.<Integer>empty().allMatch(n -> n > 1)`
- [ ] C. `Stream.of(1, 2, 3).noneMatch(n -> n > 2)`
- [ ] D. `Stream.of(3, 1, 2).sorted().findFirst().get() == 1`
- [ ] E. `Stream.of(1, 2, 3).filter(n -> n > 3).findAny().isPresent()`

### Question 7

What does this code print?

```java
import java.util.ArrayList;
import java.util.List;

public class Q07 {
    static final class Money {
        private final int[] parts;
        private final List<String> notes;

        Money(int[] parts, List<String> notes) {
            this.parts = parts.clone();
            this.notes = notes;
        }

        int first() {
            return parts[0];
        }

        int[] parts() {
            return parts;
        }

        int notes() {
            return notes.size();
        }
    }

    public static void main(String[] args) {
        int[] raw = {1, 2};
        List<String> notes = new ArrayList<>(List.of("a"));
        Money money = new Money(raw, notes);
        raw[0] = 9;
        notes.add("b");
        money.parts()[0] = 7;
        System.out.println(money.first() + " " + money.notes());
    }
}
```

- [ ] A. `1 1`
- [ ] B. `9 2`
- [ ] C. `7 2`
- [ ] D. `1 2`
- [ ] E. `7 1`

### Question 8

What does this code print?

```java
public class Q08 {
    interface Priced {
        int RATE = 10;

        int cents();

        default int withTax() {
            return cents() + tax(cents());
        }

        private int tax(int cents) {
            return cents * RATE / 100;
        }

        static Priced of(int cents) {
            return () -> cents;
        }
    }

    record Book(int cents) implements Priced {
        @Override
        public int withTax() {
            return Priced.super.withTax() - 5;
        }
    }

    public static void main(String[] args) {
        Priced plain = Priced.of(200);
        Priced book = new Book(200);
        System.out.println(plain.withTax() + " " + book.withTax() + " " + Priced.RATE);
    }
}
```

- [ ] A. `220 215 10`
- [ ] B. `220 220 10`
- [ ] C. `200 195 10`
- [ ] D. It does not compile, because an interface cannot have a private method.
- [ ] E. It does not compile, because `Priced` has more than one method and cannot be the target of a lambda.

### Question 9

What does this code print?

```java
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.NotSerializableException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;

public class Q09 {
    record Tag(String name) implements Serializable {
    }

    static class Box implements Serializable {
        private static final long serialVersionUID = 1L;
        Tag first;
        Tag second;
        transient Tag third = new Tag("t");
        Object extra;
    }

    static byte[] write(Object value) throws Exception {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(bytes)) {
            out.writeObject(value);
        }
        return bytes.toByteArray();
    }

    public static void main(String[] args) throws Exception {
        Box box = new Box();
        box.first = box.second = new Tag("a");
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(write(box)))) {
            Box copy = (Box) in.readObject();
            System.out.print((copy.first == copy.second) + " " + (copy.first == box.first) + " "
                    + copy.first.equals(box.first) + " " + copy.third + " ");
        }
        box.extra = new Thread();
        try {
            write(box);
            System.out.println("written");
        } catch (NotSerializableException e) {
            System.out.println("refused");
        }
    }
}
```

- [ ] A. `false false true null refused`
- [ ] B. `true false true null refused`
- [ ] C. `true true true null refused`
- [ ] D. `true false true Tag[name=t] refused`
- [ ] E. `true false true null written`

### Question 10

What does this code print?

```java
public class Q10 {
    public static void main(String[] args) {
        byte small = 100;
        small += 100;
        int big = Integer.MAX_VALUE;
        big++;
        long product = 1_000_000 * 3_000;
        double half = 5 / 2 + 5 / 2.0;
        int cut = (int) -3.9;
        System.out.println(small + " " + (big == Integer.MIN_VALUE) + " " + (product < 0) + " " + half + " " + cut);
    }
}
```

- [ ] A. It does not compile, because `small += 100` does not fit into a `byte`.
- [ ] B. `200 true true 4.5 -3`
- [ ] C. `-56 true false 4.5 -3`
- [ ] D. `-56 true true 4.5 -3`
- [ ] E. `-56 true true 5.0 -4`

### Question 11

Choose two. `executor` is `Executors.newFixedThreadPool(2)`, and `tasks` is a list of two `Callable<String>` objects that both return `"x"`. Which expressions are `true`? The class shown prints them in order.

```java
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ScheduledExecutorService;

public class Q11 {
    static boolean accepts(ExecutorService executor) {
        try {
            executor.submit(() -> "late");
            return true;
        } catch (RejectedExecutionException e) {
            return false;
        }
    }

    public static void main(String[] args) throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(2);
        List<Callable<String>> tasks = List.of(() -> "x", () -> "x");
        boolean a = executor.invokeAny(tasks).equals("x");
        boolean b = executor.submit(() -> { }).get() != null;
        boolean c = executor.invokeAll(tasks).get(1).isDone();
        boolean e = executor instanceof ScheduledExecutorService;
        executor.shutdown();
        boolean d = accepts(executor);
        System.out.println(a + " " + b + " " + c + " " + d + " " + e);
    }
}
```

- [ ] A. `executor.invokeAny(tasks).equals("x")`
- [ ] B. `executor.submit(() -> { }).get() != null`
- [ ] C. `executor.invokeAll(tasks).get(1).isDone()`
- [ ] D. After `executor.shutdown()`, `executor.submit(() -> "late")` returns a `Future`.
- [ ] E. `executor instanceof ScheduledExecutorService`

### Question 12

What does this code print?

```java
public class Q12 {
    enum Level { LOW, MID, HIGH }

    static int fee(Level level, int amount) {
        return switch (level) {
            case LOW -> 0;
            case MID -> {
                int base = amount / 10;
                yield base > 5 ? 5 : base;
            }
            case HIGH -> {
                if (amount > 100) {
                    yield 20;
                }
                yield 10;
            }
        };
    }

    public static void main(String[] args) {
        System.out.println(fee(Level.LOW, 500) + " " + fee(Level.MID, 80) + " " + fee(Level.HIGH, 100));
    }
}
```

- [ ] A. `0 8 10`
- [ ] B. `0 5 10`
- [ ] C. `0 5 20`
- [ ] D. `0 5 30`
- [ ] E. It does not compile, because the switch has no `default`.

### Question 13

Choose two. Which expressions are `true`? The class shown prints them in order.

```java
import java.io.IOException;

public class Q13 {
    public static void main(String[] args) {
        Throwable arithmetic = new ArithmeticException();
        Throwable io = new IOException();
        Throwable wrapped = new Exception("outer", new Error("inner"));
        Throwable overflow = new StackOverflowError();
        Throwable format = new NumberFormatException();
        boolean a = arithmetic instanceof RuntimeException;
        boolean b = io instanceof RuntimeException;
        boolean c = wrapped.getCause() instanceof Exception;
        boolean d = overflow instanceof Exception;
        boolean e = format instanceof IllegalArgumentException;
        System.out.println(a + " " + b + " " + c + " " + d + " " + e);
    }
}
```

- [ ] A. `arithmetic instanceof RuntimeException`
- [ ] B. `io instanceof RuntimeException`
- [ ] C. `wrapped.getCause() instanceof Exception`
- [ ] D. `overflow instanceof Exception`
- [ ] E. `format instanceof IllegalArgumentException`

### Question 14

`pay.api` exports the package `pay.api` with the interface `Gateway`, which has one method, `String name()`. `pay.card` and `pay.cash` each require `pay.api`. What does the program print?

```java
module pay.card {
    requires pay.api;
    provides pay.api.Gateway with pay.card.Card;
}
```

```java
package pay.card;

import pay.api.Gateway;

public class Card implements Gateway {
    private final String name;

    public Card() {
        this("card-constructor");
    }

    private Card(String name) {
        this.name = name;
    }

    public static Gateway provider() {
        return new Card("card-method");
    }

    public String name() {
        return name;
    }
}
```

```java
module pay.app {
    requires pay.api;
    uses pay.api.Gateway;
}
```

```java
package pay.app;

import java.util.ServiceLoader;
import java.util.TreeSet;
import pay.api.Gateway;

public class Main {
    public static void main(String[] args) {
        TreeSet<String> names = new TreeSet<>();
        for (Gateway gateway : ServiceLoader.load(Gateway.class)) {
            names.add(gateway.name());
        }
        System.out.println(names + " " + Main.class.getModule().getDescriptor().requires().size());
    }
}
```

The module `pay.cash` provides `Gateway` with a class whose `name()` returns `cash`.

- [ ] A. `[] 2`
- [ ] B. `[card-constructor, cash] 2`
- [ ] C. `[card-constructor, card-method, cash] 2`
- [ ] D. `[card-method, cash] 2`
- [ ] E. `[card-method, cash] 4`

### Question 15

What does this code print?

```java
import java.util.concurrent.CancellationException;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class Q15 {
    public static void main(String[] args) throws Exception {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        CountDownLatch started = new CountDownLatch(1);
        Future<String> slow = executor.submit(() -> {
            started.countDown();
            Thread.sleep(60_000);
            return "slow";
        });
        Future<String> queued = executor.submit(() -> "queued");
        started.await();
        String text = queued.cancel(false) + " " + slow.cancel(true) + " " + slow.isDone() + " " + slow.isCancelled();
        try {
            text += " " + slow.get();
        } catch (CancellationException e) {
            text += " cancelled";
        }
        executor.shutdown();
        System.out.println(text);
    }
}
```

- [ ] A. `true true true true cancelled`
- [ ] B. `false true true true cancelled`
- [ ] C. `true true false true cancelled`
- [ ] D. `true true true true slow`
- [ ] E. `true true true true`, then an `ExecutionException` with an `InterruptedException` as cause

### Question 16

What does this code print?

```java
public class Q16 {
    static class Resource implements AutoCloseable {
        private final String name;

        Resource(String name, boolean fail) {
            if (fail) {
                throw new IllegalStateException("open " + name);
            }
            this.name = name;
            System.out.print("+" + name);
        }

        @Override
        public void close() {
            System.out.print("-" + name);
        }
    }

    public static void main(String[] args) {
        try (Resource a = new Resource("a", false);
             Resource b = new Resource("b", true);
             Resource c = new Resource("c", false)) {
            System.out.print(" body");
        } catch (IllegalStateException e) {
            System.out.print(" " + e.getMessage() + " " + e.getSuppressed().length);
        } finally {
            System.out.println(" end");
        }
    }
}
```

- [ ] A. `+a open b 0 end`
- [ ] B. `+a-a open b 0 end`
- [ ] C. `+a+c body-c-a open b 0 end`
- [ ] D. `+a-b-a open b 0 end`
- [ ] E. `+a-a open b 1 end`

### Question 17

What does this code print?

```java
public class Q17 {
    public static void main(String[] args) {
        String code = "  kb-21 ";
        code.strip();
        String clean = code.strip().toUpperCase();
        String text = clean.substring(3) + clean.substring(0, 2).repeat(2) + clean.indexOf('-') + clean.charAt(clean.length() - 1);
        System.out.println(text + " " + code.length() + " " + "".isBlank() + " " + clean.replace("K", "").isEmpty());
    }
}
```

- [ ] A. `21KBKB21 5 true false`
- [ ] B. `-21KBKB21 8 true false`
- [ ] C. `21KBKB31 8 true false`
- [ ] D. `21KBKB21 8 false false`
- [ ] E. `21KBKB21 8 true false`

### Question 18

What does this code print?

```java
public class Q18 {
    public static void main(String[] args) {
        StringBuilder first = new StringBuilder("stock");
        StringBuilder second = first.append("-21").insert(0, "#");
        second.reverse().delete(0, 3).reverse();
        StringBuilder third = new StringBuilder("#stock");
        System.out.println(first + " " + (first == second) + " " + first.equals(third) + " "
                + (first.compareTo(third) == 0) + " " + first.toString().equals(third.toString()));
    }
}
```

- [ ] A. `#stock true false true true`
- [ ] B. `stock true false true true`
- [ ] C. `#stock false false true true`
- [ ] D. `#stock true true true true`
- [ ] E. `#stock-21 true false false false`

### Question 19

What is the result of the last command?

```java
module report.app {
}
```

```java
package report.app;

public class Main {
    public static void main(String[] args) {
        System.out.println("report ready");
    }
}
```

```text
$ javac -d out --module-source-path src -m report.app
$ jar --create --file mods/report.app.jar -C out/report.app .
$ java --module-path mods --module report.app
```

- [ ] A. `report ready`
- [ ] B. It fails: the module has no main class recorded.
- [ ] C. It fails: module `report.app` not found.
- [ ] D. It fails: an empty module descriptor is not allowed.
- [ ] E. It fails: a module must be started with `-jar`.

### Question 20

What is the result?

```java
public class Q20 {
    interface Printer {
        default String name() {
            return "printer";
        }
    }

    interface Scanner {
        default String name() {
            return "scanner";
        }
    }

    static abstract class Device {
        public abstract String name();
    }

    static class Copier extends Device implements Printer, Scanner {
    }

    public static void main(String[] args) {
        System.out.println(new Copier().name());
    }
}
```

- [ ] A. `printer`
- [ ] B. `scanner`
- [ ] C. It does not compile, because two interfaces declare the same default method.
- [ ] D. It compiles, and `name()` throws `AbstractMethodError`.
- [ ] E. It does not compile, because `Copier` does not implement `name()`.

### Question 21

Choose two. Which declarations compile next to the interface shown? The class shown contains all five.

```java
sealed interface Shape permits Circle, Square, Blob {}
```

- [ ] A. `record Circle(int radius) implements Shape {}`
- [ ] B. `class Square implements Shape {}`
- [ ] C. `non-sealed class Blob implements Shape {}`
- [ ] D. `final class Dot implements Shape {}`
- [ ] E. `enum Triangle implements Shape { ONLY }`

### Question 22

What does this code print?

```java
import java.util.Map;
import java.util.TreeMap;

public class Q22 {
    public static void main(String[] args) {
        TreeMap<Integer, String> map = new TreeMap<>(Map.of(10, "a", 20, "b", 30, "c"));
        System.out.println(map.floorKey(25) + " " + map.higherKey(30) + " " + map.headMap(20) + " "
                + map.descendingMap().firstKey() + " " + map.pollFirstEntry().getKey() + " " + map.size());
    }
}
```

- [ ] A. `30 null {10=a} 30 10 2`
- [ ] B. `20 30 {10=a} 30 10 2`
- [ ] C. `20 null {10=a} 30 10 2`
- [ ] D. `20 null {10=a, 20=b} 30 10 2`
- [ ] E. `20 null {10=a} 30 10 3`

### Question 23

What does this code print?

```java
public class Q23 {
    static class Printer {
        String print(Object value) {
            return "P-object";
        }

        String print(String value) {
            return "P-string";
        }
    }

    static class Fancy extends Printer {
        @Override
        String print(Object value) {
            return "F-object";
        }

        String print(Integer value) {
            return "F-integer";
        }
    }

    public static void main(String[] args) {
        Printer printer = new Fancy();
        Object text = "x";
        System.out.println(printer.print(text) + " " + printer.print("x") + " " + printer.print(5) + " "
                + ((Fancy) printer).print(5));
    }
}
```

- [ ] A. `P-string P-string F-integer F-integer`
- [ ] B. `P-object P-string P-object F-integer`
- [ ] C. `F-object P-string F-integer F-integer`
- [ ] D. `F-object P-string F-object F-integer`
- [ ] E. `F-object F-object F-object F-integer`

### Question 24

Choose three. Given these lines, which expressions are `true`? The class shown prints them in order.

```java
int[] a = {3, 1, 2};
int[] b = a.clone();
Arrays.sort(b);
int[][] grid = new int[2][3];
```

- [ ] A. `Arrays.binarySearch(b, 2) == 1`
- [ ] B. `a == b || a.equals(b) || Arrays.equals(a, b)`
- [ ] C. `Arrays.compare(new int[] {1, 2}, new int[] {1, 3}) < 0`
- [ ] D. `Arrays.mismatch(a, b) == -1`
- [ ] E. `grid.length == 2 && grid[0].length == 3 && grid[1][2] == 0`

### Question 25

What does this code print?

```java
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class Q25 {
    public static void main(String[] args) {
        String[] array = {"b", "a"};
        List<String> view = Arrays.asList(array);
        view.set(0, "z");
        List<String> copy = new ArrayList<>(view);
        copy.add("c");
        List<String> fixed = List.of(array);
        array[1] = "y";
        String text = array[0] + view.get(1) + fixed.get(1) + copy.size();
        try {
            view.add("q");
        } catch (UnsupportedOperationException e) {
            text += "U";
        }
        copy.subList(1, 3).clear();
        System.out.println(text + copy);
    }
}
```

- [ ] A. `bya3U[z]`
- [ ] B. `zaa3U[z]`
- [ ] C. `zyy3U[z]`
- [ ] D. `zya3U[z]`
- [ ] E. `zya3[z, q]`

### Question 26

What does this code print?

```java
public class Q26 {
    enum Status {
        NEW, PAID, SHIPPED;

        Status next() {
            return values()[(ordinal() + 1) % values().length];
        }
    }

    public static void main(String[] args) {
        Status status = Status.valueOf("PAID");
        String code = switch (status.next()) {
            case NEW -> "n";
            case PAID -> "p";
            case SHIPPED -> "s";
        };
        String text = code + " " + Status.SHIPPED.next() + " " + status.compareTo(Status.SHIPPED) + " " + (status == Status.PAID);
        try {
            text += " " + Status.valueOf("paid");
        } catch (IllegalArgumentException e) {
            text += " IAE";
        }
        System.out.println(text);
    }
}
```

- [ ] A. `p NEW -1 true IAE`
- [ ] B. `s NEW 1 true IAE`
- [ ] C. `s NEW -1 true PAID`
- [ ] D. `s NEW -1 true IAE`
- [ ] E. `s`, then an `ArrayIndexOutOfBoundsException` for `SHIPPED.next()`

### Question 27

Choose two. Which declarations compile? The class shown contains all five.

```java
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

public class Q27 {
    public static void main(String[] args) {
        BiFunction<Integer, Integer, Integer> a = (x, y) -> x + y;
        Function<String, Integer> b = s -> { s.length(); };
        Supplier<String> c = () -> "x".length();
        Runnable d = () -> "x".length();
        Predicate<String> e = s -> s.length();
        d.run();
        System.out.println(a.apply(1, 2));
    }
}
```

- [ ] A. `BiFunction<Integer, Integer, Integer> a = (x, y) -> x + y;`
- [ ] B. `Function<String, Integer> b = s -> { s.length(); };`
- [ ] C. `Supplier<String> c = () -> "x".length();`
- [ ] D. `Runnable d = () -> "x".length();`
- [ ] E. `Predicate<String> e = s -> s.length();`

### Question 28

What does this code print?

```java
public class Q28 {
    static class Shop {
        static String name() {
            return "shop";
        }

        String kind() {
            return "general";
        }

        String describe() {
            return name() + "/" + kind();
        }
    }

    static class Bakery extends Shop {
        static String name() {
            return "bakery";
        }

        @Override
        String kind() {
            return "bread";
        }
    }

    public static void main(String[] args) {
        Shop shop = new Bakery();
        System.out.println(shop.describe() + " " + Bakery.name() + " " + ((Shop) new Bakery()).kind());
    }
}
```

- [ ] A. `bakery/bread bakery bread`
- [ ] B. `shop/general bakery general`
- [ ] C. `shop/bread bakery bread`
- [ ] D. `shop/bread shop bread`
- [ ] E. It does not compile, because a static method cannot be redeclared in a subclass.

### Question 29

What does this code print?

```java
public class Q29 {
    interface Movable {
    }

    static class Animal {
    }

    static class Dog extends Animal implements Movable {
    }

    public static void main(String[] args) {
        Animal animal = new Animal();
        String text = (animal instanceof Movable) + " ";
        try {
            Dog dog = (Dog) animal;
            text += "dog ";
        } catch (ClassCastException e) {
            text += "CCE ";
        }
        try {
            Movable movable = (Movable) animal;
            text += "movable ";
        } catch (ClassCastException e) {
            text += "CCE ";
        }
        Dog none = (Dog) null;
        System.out.println(text + (none instanceof Dog));
    }
}
```

- [ ] A. `false CCE movable false`
- [ ] B. `false CCE CCE false`
- [ ] C. `false CCE CCE true`
- [ ] D. It does not compile, because `Animal` does not implement `Movable`.
- [ ] E. `false CCE CCE`, then a `NullPointerException`

### Question 30

What does this code print?

```java
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.Period;
import java.time.temporal.ChronoUnit;

public class Q30 {
    public static void main(String[] args) {
        Duration duration = Duration.ofMinutes(150);
        Period period = Period.ofMonths(14).plusDays(40);
        LocalTime late = LocalTime.of(23, 30).plus(duration);
        long days = ChronoUnit.DAYS.between(LocalDate.of(2025, 3, 1), LocalDate.of(2025, 2, 1));
        System.out.println(duration + " " + duration.toHours() + " " + period.normalized() + " " + late + " " + days);
    }
}
```

- [ ] A. `PT150M 2 P1Y2M40D 02:00 -28`
- [ ] B. `PT2H30M 3 P1Y2M40D 02:00 -28`
- [ ] C. `PT2H30M 2 P1Y2M40D 02:00 -28`
- [ ] D. `PT2H30M 2 P1Y3M10D 02:00 -28`
- [ ] E. `PT2H30M 2 P1Y2M40D 02:00 28`

### Question 31

Choose two. Which declarations compile? The class shown contains all five.

```java
public class Q31 {
    public static void main(String[] args) {
        int total = 10L;
        float rate = 1.5;
        char letter = 65;
        byte small = 127 + 1;
        double weight = 1_000.5e-1;
        System.out.println(letter + " " + weight);
    }
}
```

- [ ] A. `int total = 10L;`
- [ ] B. `float rate = 1.5;`
- [ ] C. `char letter = 65;`
- [ ] D. `byte small = 127 + 1;`
- [ ] E. `double weight = 1_000.5e-1;`

### Question 32

What does this code print?

```java
public class Q32 {
    static void change(int number, int[] values, StringBuilder text, String word, int... more) {
        number++;
        values[0]++;
        values = new int[] {50};
        text.append("!");
        text = new StringBuilder("new");
        word += "?";
        more[0] = 9;
    }

    public static void main(String[] args) {
        int number = 1;
        int[] values = {1};
        StringBuilder text = new StringBuilder("hi");
        String word = "w";
        int[] extra = {0};
        change(number, values, text, word, extra);
        System.out.println(number + " " + values[0] + " " + text + " " + word + " " + extra[0]);
    }
}
```

- [ ] A. `1 2 hi! w 9`
- [ ] B. `2 2 hi! w 9`
- [ ] C. `1 50 new w? 9`
- [ ] D. `1 2 hi! w? 9`
- [ ] E. `1 2 hi! w 0`

### Question 33

Choose two. `n` is an `int` variable with the value 0. Which fragments compile? The class shown has one method for each option.

```java
public class Q33 {
    static void a(int n) {
        while (false) { n++; }
    }

    static void b(int n) {
        if (false) { n++; }
    }

    static void c(int n) {
        for (;;) { n++; }
        System.out.println(n);
    }

    static void d(int n) {
        do { n++; } while (false);
        System.out.println(n);
    }

    static void e(int n) {
        int k;
        if (n > 0) { k = 1; }
        System.out.println(k);
    }

    public static void main(String[] args) {
        d(0);
    }
}
```

- [ ] A. `while (false) { n++; }`
- [ ] B. `if (false) { n++; }`
- [ ] C. `for (;;) { n++; }` followed by `System.out.println(n);`
- [ ] D. `do { n++; } while (false);` followed by `System.out.println(n);`
- [ ] E. `int k; if (n > 0) { k = 1; }` followed by `System.out.println(k);`

### Question 34

What does this code print?

```java
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class Q34 {
    record Product(String name, int price) {
    }

    static String names(List<Product> products) {
        StringBuilder text = new StringBuilder();
        for (Product product : products) {
            text.append(product.name());
        }
        return text.toString();
    }

    public static void main(String[] args) {
        List<Product> list = new ArrayList<>(List.of(new Product("b", 2), new Product("a", 2), new Product("c", 1)));
        list.sort(Comparator.comparingInt(Product::price).thenComparing(Product::name).reversed());
        String first = names(list);
        list.sort(Comparator.comparingInt(Product::price).thenComparing(Product::name, Comparator.reverseOrder()));
        System.out.println(first + " " + names(list));
    }
}
```

- [ ] A. `bac cba`
- [ ] B. `abc cba`
- [ ] C. `bac cab`
- [ ] D. `cab cba`
- [ ] E. `bac bac`

### Question 35

What does this code print?

```java
import java.nio.file.DirectoryNotEmptyException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;

public class Q35 {
    public static void main(String[] args) throws Exception {
        Path folder = Files.createTempDirectory("exam");
        Path first = folder.resolve("a.txt");
        Path second = folder.resolve("b.txt");
        Files.writeString(first, "x\ny\n");
        Files.write(first, List.of("z"), StandardOpenOption.APPEND);
        String text = "" + Files.readAllLines(first).size();
        Files.copy(first, second);
        try {
            Files.copy(first, second);
        } catch (FileAlreadyExistsException e) {
            text += " exists";
        }
        try {
            Files.delete(folder);
        } catch (DirectoryNotEmptyException e) {
            text += " full";
        }
        Files.delete(first);
        Files.delete(second);
        System.out.println(text + " " + Files.deleteIfExists(first) + " " + Files.deleteIfExists(folder));
    }
}
```

- [ ] A. `1 exists full false true`
- [ ] B. `3 full false true`
- [ ] C. `3 exists false true`
- [ ] D. `3 exists full false true`
- [ ] E. `3 exists full`, then a `NoSuchFileException`

### Question 36

What is the result of compiling these two modules together?

```java
module shop.orders {
    requires shop.billing;
    exports shop.orders;
}
```

```java
module shop.billing {
    requires transitive shop.orders;
    exports shop.billing;
}
```

Each module has one public class in the package it exports, and neither class uses the other.

- [ ] A. Both compile, since neither class uses the other.
- [ ] B. Both compile, because one of the two requirements is transitive.
- [ ] C. It does not compile: the two modules require each other.
- [ ] D. It compiles; the cycle is reported when the program starts.
- [ ] E. It does not compile, because a module cannot both require a module and export a package.

### Question 37

Choose two. Which expressions are `true`? The class shown prints them in order.

```java
import java.text.NumberFormat;
import java.text.ParseException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class Q37 {
    public static void main(String[] args) throws ParseException {
        boolean a = NumberFormat.getCurrencyInstance(Locale.US).format(1234.5).equals("$1,234.50");
        boolean b = NumberFormat.getCompactNumberInstance(Locale.US, NumberFormat.Style.SHORT).format(1500).equals("1.5K");
        boolean c = NumberFormat.getInstance(Locale.US).parse("12abc").intValue() == 12;
        boolean d = NumberFormat.getIntegerInstance(Locale.US).format(2.5).equals("3");
        boolean e = DateTimeFormatter.ISO_LOCAL_DATE.format(LocalDate.of(2025, 3, 9)).equals("2025-3-9");
        System.out.println(a + " " + b + " " + c + " " + d + " " + e);
    }
}
```

- [ ] A. `NumberFormat.getCurrencyInstance(Locale.US).format(1234.5).equals("$1,234.50")`
- [ ] B. `NumberFormat.getCompactNumberInstance(Locale.US, NumberFormat.Style.SHORT).format(1500).equals("1.5K")`
- [ ] C. `NumberFormat.getInstance(Locale.US).parse("12abc").intValue() == 12`
- [ ] D. `NumberFormat.getIntegerInstance(Locale.US).format(2.5).equals("3")`
- [ ] E. `DateTimeFormatter.ISO_LOCAL_DATE.format(LocalDate.of(2025, 3, 9)).equals("2025-3-9")`

### Question 38

What does this code print?

```java
import java.util.Arrays;
import java.util.Comparator;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Q38 {
    public static void main(String[] args) {
        String text = Stream.of("b,a", "d", "c,a")
                .flatMap(part -> Arrays.stream(part.split(",")))
                .distinct()
                .sorted(Comparator.reverseOrder())
                .skip(1)
                .limit(2)
                .collect(Collectors.joining("-", "[", "]"));
        int sum = Stream.iterate(1, n -> n * 2).limit(5).reduce(0, Integer::sum);
        System.out.println(text + " " + sum);
    }
}
```

- [ ] A. `[d-c] 31`
- [ ] B. `[a-b] 31`
- [ ] C. `[c-b-a] 31`
- [ ] D. `[c-b] 15`
- [ ] E. `[c-b] 31`

### Question 39

What does this code print?

```java
public class Q39 {
    static int calls = 0;

    static boolean check(boolean value) {
        calls++;
        return value;
    }

    public static void main(String[] args) {
        Object item = "KB-21";
        boolean first = check(false) && check(true) | check(true);
        boolean second = check(true) || check(false);
        String text = item instanceof String s && s.length() > 3 ? s.substring(0, 2) : "none";
        if (!(item instanceof Integer number)) {
            text += "!";
        } else {
            text += number;
        }
        System.out.println(first + " " + second + " " + calls + " " + text);
    }
}
```

- [ ] A. `false true 2 KB!`
- [ ] B. `false true 4 KB!`
- [ ] C. `true true 4 KB!`
- [ ] D. `false true 3 KB!`
- [ ] E. It does not compile, because `number` is used in the `else` branch.

### Question 40

What does this code print?

```java
public class Q40 {
    public static void main(String[] args) {
        String text = "";
        int i = 0;
        do {
            text += i;
        } while (i++ < 2);
        for (int a = 0, b = 6; a < b; a += 2, b--) {
            if (a == 2) {
                continue;
            }
            text += "|" + a + b;
        }
        System.out.println(text + " " + i);
    }
}
```

- [ ] A. `01|06 2`
- [ ] B. `012|06|24 3`
- [ ] C. `012|06|43 3`
- [ ] D. `012|06 2`
- [ ] E. `012|06 3`

### Question 41

What does this code print?

```java
import java.util.concurrent.locks.ReentrantLock;

public class Q41 {
    public static void main(String[] args) throws InterruptedException {
        ReentrantLock lock = new ReentrantLock();
        lock.lock();
        lock.lock();
        boolean[] other = new boolean[1];
        Thread thread = new Thread(() -> other[0] = lock.tryLock());
        thread.start();
        thread.join();
        String text = lock.getHoldCount() + " " + other[0];
        lock.unlock();
        text += " " + lock.isLocked();
        lock.unlock();
        text += " " + lock.isLocked();
        try {
            lock.unlock();
        } catch (IllegalMonitorStateException e) {
            text += " refused";
        }
        System.out.println(text);
    }
}
```

- [ ] A. The program never ends, because the second `lock()` waits for the first.
- [ ] B. `1 false true false refused`
- [ ] C. `2 false true false refused`
- [ ] D. `2 true true false refused`
- [ ] E. `2 false false false refused`

### Question 42

`stock.core` is compiled and packed into `lib/stock.core.jar`. `Peek` is compiled and run with that JAR on the class path. What does the last command print?

```java
module stock.core {
    exports stock.api;
}
```

```java
package audit;

import stock.internal.Counter;

public class Peek {
    public static void main(String[] args) {
        System.out.println(Counter.count("KB-21") + " " + Counter.class.getModule().isNamed() + " "
                + (Counter.class.getModule() == Peek.class.getModule()));
    }
}
```

```text
$ javac --class-path lib/stock.core.jar -d out/audit audit/Peek.java
$ java --class-path out/audit:lib/stock.core.jar audit.Peek
```

`Counter` is a public class in the package `stock.internal` of the module; `count` returns the length of its argument.

- [ ] A. `5 false true`
- [ ] B. `5 true false`
- [ ] C. Nothing: the `javac` command fails, because `stock.internal` is not exported.
- [ ] D. Nothing: the `java` command throws `IllegalAccessError`.
- [ ] E. Nothing: a modular JAR cannot be put on the class path.

### Question 43

What does this code print?

```java
public class Q43 {
    @SuppressWarnings("finally")
    static String run() {
        StringBuilder text = new StringBuilder();
        try {
            try {
                text.append("a");
                throw new IllegalStateException("x");
            } finally {
                text.append("b");
                throw new IllegalArgumentException("y");
            }
        } catch (IllegalStateException e) {
            text.append("c").append(e.getMessage());
        } catch (RuntimeException e) {
            text.append("d").append(e.getMessage());
        } finally {
            text.append("e");
        }
        return text.toString();
    }

    public static void main(String[] args) {
        System.out.println(run());
    }
}
```

- [ ] A. `abcxe`
- [ ] B. `abcxdye`
- [ ] C. `abdye`
- [ ] D. `adye`
- [ ] E. `abe`, then an uncaught `IllegalArgumentException`

### Question 44

What does this code print?

```java
public class Q44 {
    record Point(int x, int y) {
        static int created;

        Point {
            created++;
            if (x < 0) {
                x = 5;
            }
        }

        Point() {
            this(-1, -1);
        }

        public int x() {
            return x * 10;
        }
    }

    public static void main(String[] args) {
        Point point = new Point();
        Object other = new Point(5, -1);
        String text = switch (other) {
            case Point(int x, int y) when x == y -> "same";
            case Point(var x, var y) -> x + ":" + y;
            default -> "?";
        };
        System.out.println(point.x() + " " + point + " " + point.equals(other) + " " + text + " " + Point.created);
    }
}
```

- [ ] A. `5 Point[x=5, y=-1] true 5:-1 2`
- [ ] B. `50 Point[x=50, y=-1] true 50:-1 2`
- [ ] C. `50 Point[x=5, y=-1] false 50:-1 2`
- [ ] D. `50 Point[x=5, y=-1] true 50:-1 2`
- [ ] E. `50 Point[x=5, y=-1] true 5:-1 2`

### Question 45

What does this code print?

```java
import java.util.List;

public class Q45 {
    public static void main(String[] args) {
        List<Integer> numbers = List.of(1, 2, 3, 4, 5, 6);
        int first = numbers.parallelStream().filter(n -> n > 2).findFirst().get();
        int sum = numbers.parallelStream().reduce(0, Integer::sum);
        List<Integer> doubled = numbers.parallelStream().map(n -> n * 2).toList();
        StringBuilder text = new StringBuilder();
        numbers.parallelStream().filter(n -> n % 2 == 0).forEachOrdered(text::append);
        System.out.println(first + " " + sum + " " + doubled.get(0) + " " + text + " "
                + numbers.parallelStream().sequential().isParallel());
    }
}
```

- [ ] A. The first, third and fourth values differ from run to run.
- [ ] B. `3 21 2 246 false`
- [ ] C. `3 21 2 246 true`
- [ ] D. `3 21 2 642 false`
- [ ] E. `6 21 12 246 false`

### Question 46

What does this code print?

```java
import java.util.Comparator;
import java.util.IntSummaryStatistics;
import java.util.List;
import java.util.stream.Collectors;

public class Q46 {
    record Stats(long count, int max) {
    }

    public static void main(String[] args) {
        List<Integer> numbers = List.of(4, 9, 2, 9);
        Stats stats = numbers.stream().collect(Collectors.teeing(
                Collectors.counting(),
                Collectors.maxBy(Comparator.<Integer>naturalOrder()),
                (count, max) -> new Stats(count, max.orElse(0))));
        IntSummaryStatistics summary = numbers.stream().mapToInt(Integer::intValue).summaryStatistics();
        System.out.println(stats + " " + summary.getSum() + " " + summary.getAverage() + " "
                + numbers.stream().collect(Collectors.toSet()).size());
    }
}
```

- [ ] A. `Stats[count=4, max=9] 24 6.0 3`
- [ ] B. `Stats[count=3, max=9] 24 6.0 3`
- [ ] C. `Stats[count=4, max=9] 24 6 3`
- [ ] D. `Stats[count=4, max=9] 24 6.0 4`
- [ ] E. It does not compile, because a stream can be collected by one collector only.

### Question 47

What is the result?

```java
import java.io.FileNotFoundException;
import java.io.IOException;

public class Q47 {
    static void read(String name) throws IOException {
        if (name.isEmpty()) {
            throw new FileNotFoundException("no name");
        }
        throw new IOException("unreadable");
    }

    public static void main(String[] args) {
        try {
            read("");
        } catch (IOException e) {
            System.out.println("io " + e.getMessage());
        } catch (FileNotFoundException e) {
            System.out.println("missing " + e.getMessage());
        } finally {
            System.out.println("done");
        }
    }
}
```

- [ ] A. `missing no name`, then `done`
- [ ] B. `io no name`, then `done`
- [ ] C. `io no name`, `missing no name`, then `done`
- [ ] D. It does not compile, because `finally` cannot follow two `catch` blocks.
- [ ] E. It does not compile, because the second `catch` can never be reached.

### Question 48

Choose three. Given the three declarations, which expressions are `true`? The class shown prints them in order.

```java
Function<Integer, Integer> twice = n -> n * 2;
Function<Integer, Integer> plus = n -> n + 3;
Predicate<String> empty = String::isEmpty;
```

- [ ] A. `twice.andThen(plus).apply(5) == 13`
- [ ] B. `twice.compose(plus).apply(5) == 13`
- [ ] C. `empty.negate().and(text -> text.length() < 3).test("ab")`
- [ ] D. `BinaryOperator.minBy(Comparator.<Integer>naturalOrder()).apply(4, 2) == 4`
- [ ] E. `UnaryOperator.<Integer>identity().andThen(twice).apply(4) == 8`

### Question 49

What does this code print?

```java
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Q49 {
    public static void main(String[] args) throws InterruptedException {
        List<String> log = Collections.synchronizedList(new ArrayList<>());
        Thread thread = new Thread(() -> log.add(Thread.currentThread().getName()), "worker");
        thread.run();
        Thread.State before = thread.getState();
        thread.start();
        thread.join();
        String text = log + " " + before + " " + thread.getState();
        try {
            thread.start();
        } catch (IllegalThreadStateException e) {
            text += " refused";
        }
        System.out.println(text);
    }
}
```

- [ ] A. `[worker, worker] NEW TERMINATED refused`
- [ ] B. `[main, worker] RUNNABLE TERMINATED refused`
- [ ] C. `[main, worker] NEW RUNNABLE refused`
- [ ] D. `[main, worker, worker] NEW TERMINATED`
- [ ] E. `[main, worker] NEW TERMINATED refused`

### Question 50

Choose two. Which expressions are `true`? The class shown prints them in order.

```java
import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;

public class Q50 {
    public static void main(String[] args) throws IOException {
        boolean a = new BufferedReader(new StringReader("a\n\nb")).lines().count() == 3;
        boolean b = new ByteArrayInputStream(new byte[] {65, 66}).read() == 'A';
        boolean c = new BufferedReader(new StringReader("")).readLine() != null;
        boolean d = new ByteArrayInputStream(new byte[0]).read() == 0;
        boolean e = "é".getBytes(StandardCharsets.UTF_8).length == 1;
        System.out.println(a + " " + b + " " + c + " " + d + " " + e);
    }
}
```

- [ ] A. `new BufferedReader(new StringReader("a\n\nb")).lines().count() == 3`
- [ ] B. `new ByteArrayInputStream(new byte[] {65, 66}).read() == 'A'`
- [ ] C. `new BufferedReader(new StringReader("")).readLine() != null`
- [ ] D. `new ByteArrayInputStream(new byte[0]).read() == 0`
- [ ] E. `"é".getBytes(StandardCharsets.UTF_8).length == 1`
