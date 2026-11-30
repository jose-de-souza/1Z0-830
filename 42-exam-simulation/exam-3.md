[Index](../README.md) | [Unit 42](unit-42.md) | [Answers](exam-3-answers.md)

# Mock Exam 3

50 questions, 120 minutes, 68 percent to pass: 34 correct answers. Read the [rules](unit-42.md#how-to-sit-a-mock-exam) first, start the timer, and do not open the answers before the time is over. Where a question says "Choose two" or "Choose three", exactly that many options are right, and the question counts only if all of them are chosen and no other. Unless a question shows otherwise, the code is in a class with the needed imports.

### Question 1

Choose two. Which declarations compile? The class shown contains all five.

```java
public class Q01 {
    @FunctionalInterface
    interface A {
        int apply(int value);

        default int twice(int value) {
            return apply(apply(value));
        }
    }

    @FunctionalInterface
    interface B {
        int apply(int value);

        int undo(int value);
    }

    @FunctionalInterface
    interface C {
        default int apply(int value) {
            return value;
        }
    }

    @FunctionalInterface
    interface D {
        int apply(int value);

        boolean equals(Object other);

        static D same() {
            return value -> value;
        }
    }

    @FunctionalInterface
    static abstract class E {
        abstract int apply(int value);
    }

    public static void main(String[] args) {
        A a = value -> value + 1;
        System.out.println(a.twice(1) + D.same().apply(5));
    }
}
```

- [ ] A. Interface `A`: one abstract method and a default method
- [ ] B. Interface `B`: two abstract methods
- [ ] C. Interface `C`: a default method only
- [ ] D. Interface `D`: one abstract method, `boolean equals(Object)`, and a static method
- [ ] E. Abstract class `E` with one abstract method

### Question 2

Choose two. `Inner` is an inner class of `Outer`, and `Nested` is a static nested class of `Outer`. Which statements compile in a class other than `Outer`? The class shown contains all five.

```java
class Outer {
    class Inner {
    }

    static class Nested {
    }
}
```

- [ ] A. `Outer.Inner a = new Outer.Inner();`
- [ ] B. `Outer.Inner b = new Outer().new Inner();`
- [ ] C. `Outer.Nested c = new Outer.Nested();`
- [ ] D. `Outer.Nested d = outer.new Nested();`
- [ ] E. `Inner e = outer.new Inner();`

### Question 3

What does this code print?

```java
import java.util.function.Supplier;
import java.util.stream.Stream;

public class Q03 {
    public static void main(String[] args) {
        Stream<String> stream = Stream.of("b", "a");
        long count = stream.count();
        String result;
        try {
            stream.forEach(text -> { });
            result = "again";
        } catch (IllegalStateException e) {
            result = "used";
        }
        Supplier<Stream<String>> source = () -> Stream.of("b", "a");
        System.out.println(count + " " + result + " " + source.get().sorted().findFirst().get() + source.get().count());
    }
}
```

- [ ] A. `2 again a2`
- [ ] B. `2 used b2`
- [ ] C. `2 used a1`
- [ ] D. `2 used a2`
- [ ] E. It does not compile, because a stream cannot be stored in a variable.

### Question 4

`Shop.properties` contains `title=Shop` and `open=Open`. `Shop_de.properties` contains `title=Laden`. There are no other bundle files. What does this code print?

```java
import java.util.Locale;
import java.util.ResourceBundle;

public class Q04 {
    public static void main(String[] args) {
        Locale.setDefault(Locale.GERMANY);
        ResourceBundle bundle = ResourceBundle.getBundle("Shop", Locale.FRANCE);
        ResourceBundle root = ResourceBundle.getBundle("Shop", Locale.ROOT);
        System.out.println(bundle.getString("title") + " " + bundle.getString("open") + " " + bundle.getLocale() + " "
                + root.getString("title"));
    }
}
```

- [ ] A. `Shop Open  Shop`, with an empty locale for the first bundle
- [ ] B. A `MissingResourceException` is thrown, because there is no French bundle.
- [ ] C. `Laden Open fr_FR Shop`
- [ ] D. `Laden`, then a `MissingResourceException` for `open`
- [ ] E. `Laden Open de Shop`

### Question 5

What does this code print?

```java
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

public class Q05 {
    public static void main(String[] args) {
        Set<String> hash = new HashSet<>();
        boolean first = hash.add("a");
        boolean second = hash.add("a");
        Set<String> linked = new LinkedHashSet<>(List.of("c", "a", "b"));
        linked.retainAll(Set.of("a", "c", "x"));
        TreeSet<Integer> tree = new TreeSet<>(List.of(5, 1, 3));
        System.out.println(first + " " + second + " " + linked + " " + tree.first() + " " + tree.ceiling(4) + " "
                + tree.headSet(3, true));
    }
}
```

- [ ] A. `true true [c, a] 1 5 [1, 3]`
- [ ] B. `true false [a, c] 1 5 [1, 3]`
- [ ] C. `true false [c, a] 1 3 [1, 3]`
- [ ] D. `true false [c, a] 1 5 [1, 3]`
- [ ] E. `true false [c, a] 1 5 [1]`

### Question 6

What does this code print?

```java
import java.util.List;
import java.util.stream.Stream;

public class Q06 {
    public static void main(String[] args) {
        List<Integer> powers = Stream.iterate(1, n -> n < 40, n -> n * 3).toList();
        List<Integer> taken = Stream.of(1, 2, 5, 1, 6).takeWhile(n -> n < 5).toList();
        List<Integer> dropped = Stream.of(1, 2, 5, 1, 6).dropWhile(n -> n < 5).toList();
        long count = Stream.generate(() -> "x").limit(3).count();
        System.out.println(powers + " " + taken + " " + dropped + " " + count);
    }
}
```

- [ ] A. `[1, 3, 9, 27] [1, 2] [5, 1, 6] 3`
- [ ] B. `[1, 3, 9, 27, 81] [1, 2] [5, 1, 6] 3`
- [ ] C. `[1, 3, 9, 27] [1, 2, 1] [5, 6] 3`
- [ ] D. `[1, 3, 9, 27] [1, 2] [5, 6] 3`
- [ ] E. The program never ends, because `generate` is infinite.

### Question 7

What does this code print?

```java
public class Q07 {
    sealed interface Shape permits Circle, Rect {}
    record Point(int x, int y) {}
    record Circle(Point center, int radius) implements Shape {}
    record Rect(Point a, Point b) implements Shape {}

    static String describe(Shape shape) {
        return switch (shape) {
            case Circle(Point(var x, var y), int radius) when radius == 0 -> "dot@" + x;
            case Circle circle -> "circle" + circle.radius();
            case Rect(Point(int x1, int y1), Point p) when x1 == p.x() -> "line";
            case Rect rect -> "rect" + (rect.b().x() - rect.a().x());
        };
    }

    public static void main(String[] args) {
        System.out.println(describe(new Circle(new Point(3, 4), 0)) + " " + describe(new Circle(new Point(0, 0), 2)) + " "
                + describe(new Rect(new Point(1, 1), new Point(1, 5))) + " " + describe(new Rect(new Point(1, 1), new Point(4, 5))));
    }
}
```

- [ ] A. `circle0 circle2 line rect3`
- [ ] B. `dot@3 circle2 rect0 rect3`
- [ ] C. `dot@3 dot@0 line rect3`
- [ ] D. `dot@3 circle2 line rect3`
- [ ] E. It does not compile, because there is no `default`.

### Question 8

What does this code print?

```java
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class Q08 {
    public static void main(String[] args) {
        LocalDate end = LocalDate.of(2025, 1, 31).plusMonths(1);
        LocalDate first = end.withDayOfMonth(1);
        LocalDate parsed = LocalDate.parse("2025-12-31").plusDays(1);
        LocalDateTime time = LocalDateTime.of(first, LocalTime.of(23, 0)).plusHours(2);
        System.out.println(end + " " + first.getDayOfWeek() + " " + parsed.getYear() + " " + time + " "
                + LocalDate.of(2024, 1, 1).isLeapYear());
    }
}
```

- [ ] A. `2025-03-03 SATURDAY 2026 2025-02-02T01:00 true`
- [ ] B. `2025-02-28 SATURDAY 2025 2025-02-02T01:00 true`
- [ ] C. `2025-02-28 SATURDAY 2026 2025-02-01T01:00 true`
- [ ] D. `2025-02-28 SATURDAY 2026 2025-02-02T01:00 true`
- [ ] E. `2025-02-28 SATURDAY 2026 2025-02-02T01:00:00 true`

### Question 9

What does this code print?

```java
import java.util.List;
import java.util.function.Function;

public class Q09 {
    static <T extends Comparable<T>> T max(T first, T second) {
        return first.compareTo(second) >= 0 ? first : second;
    }

    static class Box<T> {
        private final T value;

        Box(T value) {
            this.value = value;
        }

        <R> Box<R> map(Function<T, R> function) {
            return new Box<>(function.apply(value));
        }
    }

    static double sum(List<? extends Number> numbers) {
        double total = 0;
        for (Number number : numbers) {
            total += number.doubleValue();
        }
        return total;
    }

    public static void main(String[] args) {
        Box<String> text = new Box<>("kb");
        Box<Integer> length = text.map(String::length);
        System.out.println(max("pear", "apple") + " " + max(3, 7) + " " + length.value + " " + sum(List.of(1, 2.5)) + " "
                + (text.getClass() == length.getClass()));
    }
}
```

- [ ] A. `apple 7 2 3.5 true`
- [ ] B. `pear 7 2 3.5 false`
- [ ] C. `pear 7 kb 3.5 true`
- [ ] D. `pear 7 2 3.5 true`
- [ ] E. It does not compile, because `List.of(1, 2.5)` mixes an `Integer` and a `Double`.

### Question 10

What does this code print?

```java
public class Q10 {
    static abstract class Report {
        private final String title;

        Report(String title) {
            this.title = title;
        }

        final String render() {
            return header() + ":" + body();
        }

        String header() {
            return title.toUpperCase();
        }

        abstract String body();
    }

    public static void main(String[] args) {
        Report plain = new Report("stock") {
            @Override
            String body() {
                return "ok";
            }
        };
        Report fancy = new Report("sales") {
            @Override
            String body() {
                return header().length() + "";
            }

            @Override
            String header() {
                return "*" + super.header();
            }
        };
        System.out.println(plain.render() + " " + fancy.render());
    }
}
```

- [ ] A. `STOCK:ok *SALES:5`
- [ ] B. `STOCK:ok *SALES:6`
- [ ] C. `stock:ok *sales:6`
- [ ] D. It does not compile, because an abstract class cannot be instantiated.
- [ ] E. It does not compile, because the anonymous class overrides `header()`, which `render()` uses.

### Question 11

Choose two. Which expressions are `true`? The class shown prints them in order.

```java
import java.util.Optional;

public class Q11 {
    public static void main(String[] args) {
        String missing = null;
        boolean a = Optional.ofNullable(missing).isEmpty();
        boolean b = Optional.of("x").map(text -> missing).isPresent();
        boolean c = Optional.<String>empty().orElseGet(() -> "d").equals("d");
        boolean d = Optional.of("x").filter(String::isEmpty).isPresent();
        boolean e = Optional.of("a").flatMap(text -> Optional.<String>empty()).isPresent();
        System.out.println(a + " " + b + " " + c + " " + d + " " + e);
    }
}
```

- [ ] A. `Optional.ofNullable(missing).isEmpty()`, where `missing` is `null`
- [ ] B. `Optional.of("x").map(text -> missing).isPresent()`
- [ ] C. `Optional.<String>empty().orElseGet(() -> "d").equals("d")`
- [ ] D. `Optional.of("x").filter(String::isEmpty).isPresent()`
- [ ] E. `Optional.of("a").flatMap(text -> Optional.<String>empty()).isPresent()`

### Question 12

`Vault` is a public class in the package `shop.data.secret` with a private field `code` that holds 42. What does the program print?

```java
open module shop.data {
    exports shop.data.api;
}
```

```java
module shop.app {
    requires shop.data;
}
```

```java
package shop.app;

import java.lang.reflect.Field;

public class Main {
    public static void main(String[] args) throws ReflectiveOperationException {
        Class<?> type = Class.forName("shop.data.secret.Vault");
        Field code = type.getDeclaredField("code");
        code.setAccessible(true);
        Module data = type.getModule();
        System.out.println(code.get(type.getConstructor().newInstance()) + " " + data.getDescriptor().isOpen() + " "
                + data.isOpen("shop.data.secret") + " " + data.getDescriptor().exports().size());
    }
}
```

- [ ] A. `42 true true 1`
- [ ] B. An `InaccessibleObjectException` is thrown by `setAccessible`.
- [ ] C. A `ClassNotFoundException` is thrown, because the package is not exported.
- [ ] D. `42 false true 1`
- [ ] E. `42 true true 2`

### Question 13

Choose three. `deque` is `new ArrayDeque<>(List.of(1, 2, 3))`. Which expressions are `true`, evaluated in this order? The class shown prints them.

```java
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.PriorityQueue;

public class Q13 {
    public static void main(String[] args) {
        Deque<Integer> deque = new ArrayDeque<>(List.of(1, 2, 3));
        boolean a = deque.peekFirst() == 1 && deque.peekLast() == 3;
        boolean b = deque.poll() == 3;
        boolean c = new ArrayDeque<Integer>().poll() == null;
        boolean d = new ArrayDeque<Integer>().peek() != null;
        boolean e = new PriorityQueue<>(List.of(3, 1, 2)).poll() == 1;
        System.out.println(a + " " + b + " " + c + " " + d + " " + e);
    }
}
```

- [ ] A. `deque.peekFirst() == 1 && deque.peekLast() == 3`
- [ ] B. `deque.poll() == 3`
- [ ] C. `new ArrayDeque<Integer>().poll() == null`
- [ ] D. `new ArrayDeque<Integer>().peek() != null`
- [ ] E. `new PriorityQueue<>(List.of(3, 1, 2)).poll() == 1`

### Question 14

What does this code print?

```java
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class Q14 {
    static class Key {
        final String id;

        Key(String id) {
            this.id = id;
        }

        @Override
        public boolean equals(Object other) {
            return other instanceof Key key && id.equalsIgnoreCase(key.id);
        }

        @Override
        public int hashCode() {
            return id.toLowerCase().hashCode();
        }

        @Override
        public String toString() {
            return "Key:" + id;
        }
    }

    public static void main(String[] args) {
        Map<Key, Integer> map = new HashMap<>();
        map.put(new Key("kb"), 1);
        map.put(new Key("KB"), 2);
        System.out.println(map.size() + " " + map.get(new Key("Kb")) + " " + map.keySet() + " "
                + Objects.equals(null, null) + " " + new Key("a").equals(null));
    }
}
```

- [ ] A. `1 2 [Key:kb] true false`
- [ ] B. `2 null [Key:kb, Key:KB] true false`
- [ ] C. `1 2 [Key:KB] true false`
- [ ] D. `1 1 [Key:kb] true false`
- [ ] E. `1 2 [Key:kb] true`, then a `NullPointerException`

### Question 15

What does this code print?

```java
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Supplier;

public class Q15 {
    public static void main(String[] args) {
        Supplier<List<String>> maker = ArrayList::new;
        Function<String, Integer> parse = Integer::valueOf;
        String prefix = "id-";
        Function<String, String> tag = prefix::concat;
        BiFunction<String, Integer, Character> at = String::charAt;
        Function<Integer, int[]> array = int[]::new;
        List<String> list = maker.get();
        list.add(tag.apply("7"));
        System.out.println(list + " " + (parse.apply("40") + 2) + " " + at.apply("java", 2) + " " + array.apply(3).length);
    }
}
```

- [ ] A. `[7id-] 42 v 3`
- [ ] B. `[id-7] 42 v 3`
- [ ] C. `[id-7] 402 v 3`
- [ ] D. `[id-7] 42 a 3`
- [ ] E. It does not compile, because `int[]::new` is not a valid method reference.

### Question 16

What does this code print?

```java
import java.util.Map;
import java.util.TreeMap;

public class Q16 {
    public static void main(String[] args) {
        Map<String, Integer> map = new TreeMap<>(Map.of("a", 1, "b", 2, "c", 3));
        for (Map.Entry<String, Integer> entry : map.entrySet()) {
            entry.setValue(entry.getValue() * 10);
        }
        map.keySet().remove("a");
        map.values().removeIf(value -> value > 25);
        String result;
        try {
            Map.of("k", 1).put("k", 2);
            result = "changed";
        } catch (UnsupportedOperationException e) {
            result = "fixed";
        }
        System.out.println(map + " " + result + " " + map.containsValue(20));
    }
}
```

- [ ] A. `{a=1, b=2, c=3} fixed false`
- [ ] B. `{a=10, b=20, c=30} fixed true`
- [ ] C. `{b=20} fixed true`
- [ ] D. `{b=20} changed true`
- [ ] E. A `ConcurrentModificationException` is thrown in the loop.

### Question 17

What does this code print?

```java
public class Q17 {
    public static void main(String[] args) {
        int[] values = {1, 2, 3, 4};
        for (int value : values) {
            value *= 2;
        }
        int sum = 0;
        for (int i = 0; i < values.length; i++) {
            if (values[i] % 2 == 0) {
                values[i]++;
                continue;
            }
            sum += values[i];
        }
        int k = 10;
        while (k-- > 7) {
            sum++;
        }
        System.out.println(sum + " " + values[1] + values[3] + " " + k);
    }
}
```

- [ ] A. `10 610 6`
- [ ] B. `7 35 7`
- [ ] C. `13 35 6`
- [ ] D. `7 35 6`
- [ ] E. `8 35 6`

### Question 18

What does this code print?

```java
import java.util.Arrays;

public class Q18 {
    public static void main(String[] args) {
        int[][] grid = new int[2][];
        grid[0] = new int[] {1, 2, 3};
        grid[1] = new int[2];
        Arrays.fill(grid[1], 7);
        int[] copy = new int[4];
        System.arraycopy(grid[0], 1, copy, 2, 2);
        Object[] objects = new String[1];
        String result;
        try {
            objects[0] = 1;
            result = "stored";
        } catch (ArrayStoreException e) {
            result = "refused";
        }
        System.out.println(grid[1].length + " " + Arrays.toString(copy) + " " + Arrays.deepToString(grid) + " " + result);
    }
}
```

- [ ] A. `3 [0, 0, 2, 3] [[1, 2, 3], [7, 7, 7]] refused`
- [ ] B. `2 [2, 3, 0, 0] [[1, 2, 3], [7, 7]] refused`
- [ ] C. `2 [0, 0, 1, 2] [[1, 2, 3], [7, 7]] refused`
- [ ] D. `2 [0, 0, 2, 3] [[1, 2, 3], [7, 7]] stored`
- [ ] E. `2 [0, 0, 2, 3] [[1, 2, 3], [7, 7]] refused`

### Question 19

Choose three. Given the declarations, which expressions are `true`? The class shown prints them in order.

```java
interface Payable {}
class Staff {}
class Manager extends Staff implements Payable {}
class Intern extends Staff {}

Staff staff = new Manager();
Object other = new Intern();
Payable payable = (Payable) staff;
Staff none = null;
```

- [ ] A. `staff instanceof Payable`
- [ ] B. `other instanceof Payable`
- [ ] C. `staff.getClass() == Staff.class`
- [ ] D. `payable == staff`
- [ ] E. `!(none instanceof Staff)`

### Question 20

What does this code print?

```java
public class Q20 {
    interface A {
        default String who() {
            return "A";
        }

        static String make() {
            return "sA";
        }
    }

    interface B extends A {
        @Override
        default String who() {
            return "B" + A.super.who();
        }
    }

    interface C extends A {
    }

    static class D implements B, C {
    }

    static class E implements B, C {
        @Override
        public String who() {
            return "E" + B.super.who();
        }
    }

    public static void main(String[] args) {
        System.out.println(new D().who() + " " + new E().who() + " " + A.make());
    }
}
```

- [ ] A. `A EBA sA`
- [ ] B. `BA EA sA`
- [ ] C. `BA EBA sA`
- [ ] D. It does not compile, because `D` inherits `who()` from two interfaces.
- [ ] E. It does not compile, because `A.super.who()` is not allowed in an interface.

### Question 21

What does this code print?

```java
public class Q21 {
    static class StockException extends Exception {
        StockException(String message) {
            super(message);
        }
    }

    static int calls = 0;

    static int check(int stock) throws StockException {
        if (stock < 0) {
            throw new StockException("negative");
        }
        if (stock == 0) {
            throw new IllegalStateException("empty");
        }
        return stock;
    }

    static String run(int stock) {
        try {
            return "ok" + check(stock);
        } catch (StockException | IllegalStateException e) {
            return e.getClass().getSimpleName().charAt(0) + ":" + e.getMessage();
        } finally {
            calls++;
        }
    }

    public static void main(String[] args) {
        System.out.println(run(5) + " " + run(-1) + " " + run(0) + " " + calls);
    }
}
```

- [ ] A. `ok5 S:negative I:empty 2`
- [ ] B. `ok5 S:negative`, then an uncaught `IllegalStateException`
- [ ] C. `ok5 S:negative I:empty 3`
- [ ] D. `ok5 E:negative I:empty 3`
- [ ] E. It does not compile, because a checked and an unchecked exception cannot share a `catch` clause.

### Question 22

What does this code print?

```java
public class Q22 {
    public static void main(String[] args) {
        StringBuilder text = new StringBuilder();
        int i = 0;
        do {
            i++;
            switch (i) {
                case 1:
                    text.append("a");
                    continue;
                case 2:
                    text.append("b");
                    break;
                case 3:
                    text.append("c");
                default:
                    text.append("d");
            }
            text.append(i);
        } while (i < 4);
        System.out.println(text);
    }
}
```

- [ ] A. `ab2cd3d4`
- [ ] B. `a1b2cd3d4`
- [ ] C. `ab2c3d4`
- [ ] D. `ab2cd3`
- [ ] E. It does not compile, because `continue` is not allowed inside a `switch`.

### Question 23

Choose two. Which expressions are `true`? The class shown prints them in order.

```java
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.Period;

public class Q23 {
    public static void main(String[] args) {
        boolean a = Duration.ofDays(1).equals(Duration.ofHours(24));
        boolean b = Period.ofDays(7).equals(Period.ofWeeks(1));
        boolean c = Period.ofMonths(12).equals(Period.ofYears(1));
        boolean d = LocalDate.of(2025, 1, 1).isBefore(LocalDate.of(2025, 1, 1));
        boolean e = LocalTime.MIDNIGHT.minusMinutes(1).isBefore(LocalTime.MIDNIGHT);
        System.out.println(a + " " + b + " " + c + " " + d + " " + e);
    }
}
```

- [ ] A. `Duration.ofDays(1).equals(Duration.ofHours(24))`
- [ ] B. `Period.ofDays(7).equals(Period.ofWeeks(1))`
- [ ] C. `Period.ofMonths(12).equals(Period.ofYears(1))`
- [ ] D. `LocalDate.of(2025, 1, 1).isBefore(LocalDate.of(2025, 1, 1))`
- [ ] E. `LocalTime.MIDNIGHT.minusMinutes(1).isBefore(LocalTime.MIDNIGHT)`

### Question 24

What does this code print?

```java
import java.util.ArrayList;
import java.util.List;

public class Q24 {
    public static void main(String[] args) {
        int sum = Integer.parseInt("12") + Integer.valueOf("3");
        Integer five = 5;
        Long big = 5L;
        List<Integer> list = new ArrayList<>(List.of(5, 6, 7));
        list.remove(five);
        Double zero = 0.0;
        System.out.println(sum + " " + five.equals(5) + " " + big.equals(5) + " " + list + " " + zero.equals(-0.0) + " "
                + Character.isDigit('7') + Boolean.parseBoolean("TRUE"));
    }
}
```

- [ ] A. `123 true false [6, 7] false truetrue`
- [ ] B. `15 true true [6, 7] false truetrue`
- [ ] C. `15 true false [5, 6] false truetrue`
- [ ] D. `15 true false [6, 7] true truetrue`
- [ ] E. `15 true false [6, 7] false truetrue`

### Question 25

What does this code print?

```java
public class Q25 {
    public static void main(String[] args) {
        System.out.println(Math.floor(-0.5) + " " + Math.round(2.5) + " " + (Math.abs(Integer.MIN_VALUE) < 0) + " "
                + Math.max(1, 2.0) + " " + Math.pow(2, 3) + " " + Math.floorMod(-7, 3) + " " + Math.sqrt(-1));
    }
}
```

- [ ] A. `-1.0 3 true 2.0 8.0 2 NaN`
- [ ] B. `-0.0 3 true 2.0 8.0 2 NaN`
- [ ] C. `-1.0 3.0 true 2.0 8.0 2 NaN`
- [ ] D. `-1.0 3 false 2.0 8.0 2 NaN`
- [ ] E. `-1.0 3 true 2.0 8.0 -1 NaN`

### Question 26

What does this code print?

```java
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.IntStream;

public class Q26 {
    public static void main(String[] args) {
        ConcurrentHashMap<Boolean, Integer> counts = new ConcurrentHashMap<>();
        IntStream.rangeClosed(1, 1000).parallel().forEach(i -> counts.merge(i % 2 == 0, 1, Integer::sum));
        List<Integer> shared = Collections.synchronizedList(new ArrayList<>());
        IntStream.range(0, 1000).parallel().forEach(shared::add);
        List<Integer> collected = IntStream.range(0, 1000).parallel().boxed().toList();
        System.out.println(counts.get(true) + " " + counts.get(false) + " " + shared.size() + " " + collected.get(999));
    }
}
```

- [ ] A. The first three numbers can be smaller, because updates from several threads get lost.
- [ ] B. `500 500 1000`, and a last number that differs from run to run
- [ ] C. `500 500 1000 999`
- [ ] D. A `ConcurrentModificationException` is thrown.
- [ ] E. `1000 null 1000 999`

### Question 27

What does this code print?

```java
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.stream.Stream;

public class Q27 {
    static long count(Stream<Path> paths) {
        try (paths) {
            return paths.count();
        }
    }

    public static void main(String[] args) throws Exception {
        Path root = Files.createTempDirectory("exam");
        Files.createDirectories(root.resolve("a").resolve("b"));
        Files.writeString(root.resolve("a").resolve("x.txt"), "1");
        Files.writeString(root.resolve("a").resolve("b").resolve("y.txt"), "22");
        Files.writeString(root.resolve("z.log"), "333");
        long all = count(Files.walk(root));
        long near = count(Files.walk(root, 1));
        long text = count(Files.find(root, 5, (path, attributes) -> attributes.isRegularFile() && path.toString().endsWith(".txt")));
        long listed = count(Files.list(root));
        try (Stream<Path> paths = Files.walk(root)) {
            for (Path path : paths.sorted(Comparator.reverseOrder()).toList()) {
                Files.delete(path);
            }
        }
        System.out.println(all + " " + near + " " + text + " " + listed + " " + Files.exists(root));
    }
}
```

- [ ] A. `5 2 2 2 false`
- [ ] B. `3 3 2 2 false`
- [ ] C. `6 3 2 2 false`
- [ ] D. `6 3 3 2 false`
- [ ] E. `6 3 2 3 false`

### Question 28

The class is compiled and packed into `app.jar`. What does `jdeps --print-module-deps app.jar` print?

```java
package tools.report;

import java.sql.Date;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        System.out.println(List.of(Date.valueOf("2025-03-09")));
    }
}
```

- [ ] A. `java.base`
- [ ] B. `java.base,java.sql`
- [ ] C. `java.sql,java.util`
- [ ] D. `java.base,java.logging,java.sql,java.transaction.xa,java.xml`
- [ ] E. `app.jar -> java.base` and `app.jar -> java.sql`, on two lines

### Question 29

Choose three. `folder` is a new empty temporary folder, and `empty` is a file created in it with `Files.createFile`. Which expressions are `true`? The class shown prints them in order.

```java
import java.nio.file.Files;
import java.nio.file.Path;

public class Q29 {
    public static void main(String[] args) throws Exception {
        Path folder = Files.createTempDirectory("exam");
        Path empty = Files.createFile(folder.resolve("empty.txt"));
        boolean a = Files.isDirectory(folder) && !Files.isDirectory(empty);
        boolean b = Files.size(empty) == 0;
        boolean c = Files.exists(folder.resolve("none.txt"));
        boolean d = Files.readString(empty).isEmpty() && Files.readAllLines(empty).isEmpty();
        boolean e = Files.isRegularFile(folder) || Files.notExists(empty);
        Files.delete(empty);
        Files.delete(folder);
        System.out.println(a + " " + b + " " + c + " " + d + " " + e);
    }
}
```

- [ ] A. `Files.isDirectory(folder) && !Files.isDirectory(empty)`
- [ ] B. `Files.size(empty) == 0`
- [ ] C. `Files.exists(folder.resolve("none.txt"))`
- [ ] D. `Files.readString(empty).isEmpty() && Files.readAllLines(empty).isEmpty()`
- [ ] E. `Files.isRegularFile(folder) || Files.notExists(empty)`

### Question 30

What does this code print?

```java
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.Scanner;

public class Q30 {
    public static void main(String[] args) throws IOException {
        StringWriter out = new StringWriter();
        BufferedWriter buffered = new BufferedWriter(out);
        buffered.write("ab");
        int before = out.toString().length();
        buffered.flush();
        int after = out.toString().length();
        PrintWriter printer = new PrintWriter(out);
        printer.printf("%d-%s", 7, "x");
        printer.print(true);
        printer.flush();
        Scanner scanner = new Scanner("12 kb 3.5");
        int number = scanner.nextInt();
        String word = scanner.next();
        System.out.println(before + " " + after + " " + out + " " + (number + 1) + word + " " + scanner.hasNextInt());
    }
}
```

- [ ] A. `2 2 ab7-xtrue 13kb false`
- [ ] B. `0 2 ab7-xtrue 13kb false`
- [ ] C. `0 2 ab7-x true 13kb false`
- [ ] D. `0 2 ab7-xtrue 121kb false`
- [ ] E. `0 2 ab7-xtrue 13kb`, then an `InputMismatchException`

### Question 31

The class `stock.Counter` is packed into `mods/stock-tools-1.4.jar` with the manifest file shown. The JAR has no module descriptor. What does the program print?

```text
Automatic-Module-Name: acme.stock
```

```java
module report.app {
    requires acme.stock;
}
```

```java
package report.app;

import stock.Counter;

public class Main {
    public static void main(String[] args) {
        Module library = Counter.class.getModule();
        System.out.println(library.getName() + " " + library.getDescriptor().isAutomatic() + " "
                + Main.class.getModule().getDescriptor().isAutomatic());
    }
}
```

```text
$ jar --create --file mods/stock-tools-1.4.jar --manifest lib.mf -C out/lib .
$ javac --module-path mods -d out/app --module-source-path src -m report.app
$ java --module-path mods:out/app --module report.app/report.app.Main
```

- [ ] A. Nothing: `report.app` does not compile, because the module is named `stock.tools`.
- [ ] B. `stock.tools true false`
- [ ] C. `stock true false`
- [ ] D. `acme.stock false false`
- [ ] E. `acme.stock true false`

### Question 32

Choose two. Which expressions are `true`? The class shown prints them in order.

```java
public class Q32 {
    public static void main(String[] args) {
        boolean a = new Thread(() -> { }).getState() == Thread.State.NEW;
        boolean b = Thread.ofVirtual().unstarted(() -> { }).isDaemon();
        boolean c = Thread.ofPlatform().unstarted(() -> { }).isVirtual();
        Thread.currentThread().interrupt();
        boolean d = Thread.interrupted() && Thread.currentThread().isInterrupted();
        boolean e = new Thread(() -> { }).isAlive();
        System.out.println(a + " " + b + " " + c + " " + d + " " + e);
    }
}
```

- [ ] A. `new Thread(() -> { }).getState() == Thread.State.NEW`
- [ ] B. `Thread.ofVirtual().unstarted(() -> { }).isDaemon()`
- [ ] C. `Thread.ofPlatform().unstarted(() -> { }).isVirtual()`
- [ ] D. After `Thread.currentThread().interrupt()`: `Thread.interrupted() && Thread.currentThread().isInterrupted()`
- [ ] E. `new Thread(() -> { }).isAlive()`

### Question 33

What does this code print?

```java
public class Q33 {
    public static void main(String[] args) {
        int a = -7 / 2;
        int b = -7 % 2;
        int c = 5 & 3 | 8;
        int d = 1 << 3 + 1;
        int x, y;
        x = y = 3;
        x += y++ * 2;
        var e = true ? 1 : 2.0;
        System.out.println(a + " " + b + " " + c + " " + d + " " + x + y + " " + e);
    }
}
```

- [ ] A. `-4 1 9 16 94 1.0`
- [ ] B. `-3 -1 9 16 94 1.0`
- [ ] C. `-3 -1 9 9 94 1.0`
- [ ] D. `-3 -1 9 16 94 1`
- [ ] E. `-3 -1 9 16 114 1.0`

### Question 34

Choose two. Which methods compile? The class shown contains all five.

```java
import java.io.IOException;

public class Q34 {
    void a() {
        throw new Exception("a");
    }

    void b() {
        throw new RuntimeException("b");
    }

    void c() throws IOException {
    }

    void d() {
        try {
            System.out.println("d");
        } catch (IOException e) {
            System.out.println("failed");
        }
    }

    void e() {
        try {
            throw new IOException("e");
        } finally {
            System.out.println("done");
        }
    }

    public static void main(String[] args) {
        new Q34().b();
    }
}
```

- [ ] A. `void a() { throw new Exception("a"); }`
- [ ] B. `void b() { throw new RuntimeException("b"); }`
- [ ] C. `void c() throws IOException { }`
- [ ] D. `d()`, which catches `IOException` around `System.out.println("d")`
- [ ] E. `e()`, with `try { throw new IOException("e"); } finally { ... }`

### Question 35

What does this code print?

```java
public class Q35 {
    static class Config {
        static final int SIZE = Integer.parseInt("x1");

        static void touch() {
        }
    }

    public static void main(String[] args) {
        try {
            Config.touch();
        } catch (ExceptionInInitializerError e) {
            System.out.print("first:" + e.getCause().getClass().getSimpleName());
        }
        try {
            Config.touch();
        } catch (NoClassDefFoundError e) {
            System.out.println(" second:" + e.getClass().getSimpleName());
        }
    }
}
```

- [ ] A. `first:NumberFormatException`, and the second call returns normally
- [ ] B. `first:NumberFormatException second:NoClassDefFoundError`
- [ ] C. `first:NumberFormatException`, then another `ExceptionInInitializerError`
- [ ] D. A `NumberFormatException` is thrown by the first call and not caught.
- [ ] E. It does not compile, because `Integer.parseInt("x1")` cannot be the value of a constant.

### Question 36

Choose two. Which expressions are `true`? The class shown prints them in order.

```java
public class Q36 {
    public static void main(String[] args) {
        String padded = " x ";
        boolean a = "abc".substring(1, 1).isEmpty();
        boolean b = "a,b,,".split(",").length == 4;
        boolean c = "Java".compareTo("JavaScript") < 0;
        boolean d = padded.trim() == "x";
        boolean e = String.join("-", "a", "b").length() == 2;
        System.out.println(a + " " + b + " " + c + " " + d + " " + e);
    }
}
```

- [ ] A. `"abc".substring(1, 1).isEmpty()`
- [ ] B. `"a,b,,".split(",").length == 4`
- [ ] C. `"Java".compareTo("JavaScript") < 0`
- [ ] D. `padded.trim() == "x"`, where `padded` is `" x "`
- [ ] E. `String.join("-", "a", "b").length() == 2`

### Question 37

What does this code print?

```java
import java.util.List;
import java.util.function.Supplier;

public class Q37 {
    static List<Supplier<String>> build(String prefix) {
        int[] counter = {0};
        record Pair(String text, int number) {
        }
        class Local {
            String next() {
                return prefix + ++counter[0];
            }
        }
        Local local = new Local();
        return List.of(local::next, () -> new Pair(prefix, counter[0]).toString(), local::next);
    }

    public static void main(String[] args) {
        List<Supplier<String>> suppliers = build("x");
        System.out.println(suppliers.get(0).get() + " " + suppliers.get(1).get() + " " + suppliers.get(2).get() + " "
                + suppliers.get(1).get());
    }
}
```

- [ ] A. `x1 Pair[text=x, number=0] x2 Pair[text=x, number=0]`
- [ ] B. `x1 Pair[text=x, number=1] x2 Pair[text=x, number=2]`
- [ ] C. `x1 Pair[text=x, number=1] x1 Pair[text=x, number=1]`
- [ ] D. It does not compile, because the local class changes a captured variable.
- [ ] E. It does not compile, because a record cannot be declared inside a method.

### Question 38

Choose two. Given the two methods, which calls compile? The class shown contains all five.

```java
static String pack(int... numbers) { return "int"; }
static String pack(Integer... numbers) { return "Integer"; }
```

- [ ] A. `pack();`
- [ ] B. `pack(1);`
- [ ] C. `pack(new int[] {1});`
- [ ] D. `pack(Integer.valueOf(1), 2);`
- [ ] E. `pack(new Integer[] {1});`

### Question 39

What does this code print?

```java
public class Q39 {
    public static void main(String[] args) throws InterruptedException {
        Thread virtual = Thread.ofVirtual().name("v1").unstarted(() -> { });
        Thread platform = Thread.ofPlatform().unstarted(() -> { });
        String text = virtual.isVirtual() + " " + virtual.isDaemon() + " " + platform.isDaemon() + " " + virtual.getState();
        virtual.start();
        virtual.join();
        Thread quick = Thread.startVirtualThread(() -> { });
        quick.join();
        System.out.println(text + " " + virtual.getState() + " " + quick.getName().isEmpty() + " " + virtual.getName());
    }
}
```

- [ ] A. `true false false NEW TERMINATED true v1`
- [ ] B. `true true true NEW TERMINATED true v1`
- [ ] C. `true true false RUNNABLE TERMINATED true v1`
- [ ] D. `true true false NEW TERMINATED true v1`
- [ ] E. `true true false NEW TERMINATED false v1`

### Question 40

Choose two. `n` is an `int` parameter. Which fragments compile? The class shown has one method for each option.

```java
public class Q40 {
    static void a(int n) {
        int a = switch (n) { case 1 -> 10; };
    }

    static void b(int n) {
        int b = switch (n) { case 1 -> 10; default -> 20; };
    }

    static void c(int n) {
        switch (n) { case 1: System.out.println("one"); }
    }

    static void d(int n) {
        int d;
        switch (n) { case 1 -> d = 1; }
        System.out.println(d);
    }

    static void e(int n) {
        final int e;
        e = 1;
        e = n;
    }

    public static void main(String[] args) {
        c(1);
    }
}
```

- [ ] A. `int a = switch (n) { case 1 -> 10; };`
- [ ] B. `int b = switch (n) { case 1 -> 10; default -> 20; };`
- [ ] C. `switch (n) { case 1: System.out.println("one"); }`
- [ ] D. `int d; switch (n) { case 1 -> d = 1; }` followed by `System.out.println(d);`
- [ ] E. `final int e; e = 1; e = n;`

### Question 41

What does this code print?

```java
import java.util.ArrayList;
import java.util.List;
import java.util.ListIterator;

public class Q41 {
    public static void main(String[] args) {
        List<Integer> list = new ArrayList<>(List.of(4, 1, 3, 2));
        list.removeIf(number -> number % 2 == 0);
        list.replaceAll(number -> number * 10);
        list.add(0, 20);
        ListIterator<Integer> iterator = list.listIterator();
        while (iterator.hasNext()) {
            int value = iterator.next();
            if (value == 10) {
                iterator.set(15);
            }
            if (value == 30) {
                iterator.add(40);
            }
        }
        list.sort(null);
        System.out.println(list + " " + list.indexOf(30) + " " + list.contains(10));
    }
}
```

- [ ] A. `[20, 15, 30, 40] 2 false`
- [ ] B. `[15, 20, 30, 40] 2 false`
- [ ] C. `[10, 20, 30, 40] 2 true`
- [ ] D. `[15, 20, 30] 2 false`
- [ ] E. A `ConcurrentModificationException` is thrown.

### Question 42

What does this code print?

```java
import java.util.concurrent.atomic.AtomicInteger;

public class Q42 {
    public static void main(String[] args) {
        AtomicInteger number = new AtomicInteger(5);
        int a = number.getAndIncrement();
        int b = number.incrementAndGet();
        boolean c = number.compareAndSet(5, 10);
        boolean d = number.compareAndSet(7, 10);
        int e = number.updateAndGet(value -> value * 2);
        int f = number.getAndAdd(-20);
        System.out.println(a + " " + b + " " + c + " " + d + " " + e + " " + f + " " + number);
    }
}
```

- [ ] A. `5 7 false true 20 20 0`
- [ ] B. `6 7 false true 20 20 0`
- [ ] C. `5 7 true true 20 20 0`
- [ ] D. `5 7 false true 20 0 0`
- [ ] E. `5 7 false true 14 14 -6`

### Question 43

What does this code print?

```java
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

public class Q43 {
    record Item(String type, String name, int price) {
    }

    public static void main(String[] args) {
        List<Item> items = List.of(new Item("in", "kb", 50), new Item("in", "ms", 20), new Item("out", "hd", 80),
                new Item("usb", "cable", 5));
        Map<String, List<String>> names = items.stream().collect(Collectors.groupingBy(Item::type, TreeMap::new,
                Collectors.filtering(item -> item.price() > 30, Collectors.mapping(Item::name, Collectors.toList()))));
        Map<Boolean, Long> counts = items.stream().collect(Collectors.partitioningBy(item -> item.price() > 60, Collectors.counting()));
        System.out.println(names + " " + counts);
    }
}
```

- [ ] A. `{in=[kb, ms], out=[hd], usb=[cable]} {false=3, true=1}`
- [ ] B. `{in=[kb], out=[hd]} {false=3, true=1}`
- [ ] C. `{in=[kb], out=[hd], usb=[]} {true=1, false=3}`
- [ ] D. `{in=[kb], out=[hd], usb=[]} {false=3}`
- [ ] E. `{in=[kb], out=[hd], usb=[]} {false=3, true=1}`

### Question 44

What does this code print?

```java
public class Q44 {
    static String rate(String code, int stock) {
        String size = switch (code) {
            case "KB", "MS" -> "small";
            case "HD" -> stock > 5 ? "bulk" : "medium";
            default -> {
                String text = code.toLowerCase();
                yield text.isEmpty() ? "none" : text;
            }
        };
        return stock == 0 ? "out" : stock < 3 ? "low-" + size : size;
    }

    public static void main(String[] args) {
        System.out.println(rate("MS", 2) + " " + rate("HD", 5) + " " + rate("TV", 9) + " " + rate("", 0));
    }
}
```

- [ ] A. `small medium tv out`
- [ ] B. `low-small bulk tv out`
- [ ] C. `low-small medium tv out`
- [ ] D. `low-small medium TV out`
- [ ] E. `low-small medium tv none`

### Question 45

What does this code print?

```java
public class Q45 {
    static class Product {
        final String name;

        Product() {
            this("none");
            System.out.print("1");
        }

        Product(String name) {
            this.name = name;
            System.out.print("2");
        }
    }

    static class Book extends Product {
        Book() {
            this(0);
            System.out.print("3");
        }

        Book(int pages) {
            System.out.print("4");
        }

        Book(String title) {
            super(title);
            System.out.print("5");
        }
    }

    public static void main(String[] args) {
        Book first = new Book();
        Book second = new Book("Java");
        System.out.println(" " + first.name + " " + second.name);
    }
}
```

- [ ] A. `43125 none Java`
- [ ] B. `24325 null Java`
- [ ] C. `214325 null Java`
- [ ] D. `2143215 none Java`
- [ ] E. `214325 none Java`

### Question 46

What does this code print?

```java
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.NumberFormat;
import java.util.Locale;

public class Q46 {
    public static void main(String[] args) {
        DecimalFormatSymbols us = DecimalFormatSymbols.getInstance(Locale.US);
        System.out.println(String.format(Locale.GERMANY, "%,d", 1234567) + " "
                + NumberFormat.getPercentInstance(Locale.US).format(0.5) + " "
                + NumberFormat.getInstance(Locale.GERMANY).format(1.5) + " "
                + new DecimalFormat("#,##0.00", us).format(1234.5) + " "
                + new DecimalFormat("000.#", us).format(4.25));
    }
}
```

- [ ] A. `1,234,567 50% 1,5 1,234.50 004.2`
- [ ] B. `1.234.567 0.5% 1,5 1,234.50 004.2`
- [ ] C. `1.234.567 50% 1.5 1,234.50 004.2`
- [ ] D. `1.234.567 50% 1,5 1,234.50 004.2`
- [ ] E. `1.234.567 50% 1,5 1,234.5 4.3`

### Question 47

What does this code print?

```java
public class Q47 {
    static class Resource implements AutoCloseable {
        private final String name;

        Resource(String name) {
            this.name = name;
        }

        @Override
        public void close() {
            System.out.print(name);
            throw new IllegalStateException("close " + name);
        }
    }

    public static void main(String[] args) {
        Resource a = new Resource("a");
        Resource b = new Resource("b");
        try (a; b) {
            System.out.print("body ");
        } catch (IllegalStateException e) {
            System.out.println(" " + e.getMessage() + " " + e.getSuppressed().length + " " + e.getSuppressed()[0].getMessage());
        }
    }
}
```

- [ ] A. `body ba close b 1 close a`
- [ ] B. `body ab close a 1 close b`
- [ ] C. `body b close b 0`, then an `ArrayIndexOutOfBoundsException`
- [ ] D. `body ba close a 1 close b`
- [ ] E. It does not compile, because resources must be declared in the `try` header.

### Question 48

Which method of `Child` makes this code fail to compile?

```java
public class Q48 {
    static class Base {
        protected void save() {
        }

        public Object load() {
            return "";
        }

        void log() {
        }

        static void reset() {
        }

        protected void archive() {
        }
    }

    static class Child extends Base {
        @Override
        public void save() {
        }

        @Override
        public String load() {
            return "";
        }

        @Override
        protected void log() {
        }

        static void reset() {
        }

        @Override
        void archive() {
        }
    }

    public static void main(String[] args) {
        new Child().save();
    }
}
```

- [ ] A. `save()`
- [ ] B. `load()`
- [ ] C. `log()`
- [ ] D. `reset()`
- [ ] E. `archive()`

### Question 49

Choose two. `shop.core` is a module that exports the package `shop.core`. The module `shop.web` has the packages `shop.web` and `shop.web.pages`, each with one public class. There is no module `shop.payments`. Which directives do not compile?

```java
module shop.web {
    requires shop.core;
    requires shop.core;
    exports shop.web to shop.core;
    opens shop.web.pages;
    requires shop.payments;
}
```

- [ ] A. The first `requires shop.core;`
- [ ] B. The second `requires shop.core;`
- [ ] C. `exports shop.web to shop.core;`
- [ ] D. `opens shop.web.pages;`
- [ ] E. `requires shop.payments;`

### Question 50

What does this code print?

```java
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class Q50 {
    public static void main(String[] args) {
        List<String> words = List.of("kb", "ms", "hd", "kb", "kb", "ms");
        Map<String, Long> counts = words.stream().collect(Collectors.groupingBy(word -> word, Collectors.counting()));
        String top = counts.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed().thenComparing(Map.Entry.comparingByKey()))
                .map(entry -> entry.getKey() + entry.getValue())
                .collect(Collectors.joining(" "));
        String result;
        try {
            words.stream().collect(Collectors.toMap(word -> word, String::length));
            result = "map";
        } catch (IllegalStateException e) {
            result = "duplicate";
        }
        System.out.println(top + " " + result);
    }
}
```

- [ ] A. `hd1 ms2 kb3 duplicate`
- [ ] B. `kb3 ms2 hd1 map`
- [ ] C. `kb3 ms2 hd1 duplicate`
- [ ] D. `kb1 ms1 hd1 duplicate`
- [ ] E. The order of the three parts differs from run to run.
