[Index](../README.md)

# Java SE 21 Professional Exam Simulation

## Goal

Complete one original, full-length practice examination under realistic time pressure. This simulation contains 50 questions and allows 120 minutes, matching the publicly listed scale for Oracle exam `1Z0-830` at the time this unit was reviewed.

The questions combine multiple Java 21 rules and deliberately include plausible distractors. They are original practice material, not copied or reconstructed Oracle exam content.

## Verify Current Official Details

Exam logistics change. Before purchasing or scheduling, verify every detail on the current official pages:

- [Java SE 21 Developer Professional - 1Z0-830](https://mylearn.oracle.com/ou/exam/java-se-21-developer-professional-1z0-830/105037/139080/220555)
- [Oracle Certification](https://www.oracle.com/education/certification/)
- [Oracle Certification Program Guidelines](https://www.oracle.com/education/certification/guidelines/)
- [Oracle University Exam Preparation](https://www.oracle.com/education/certification/exam-prep/)

At review time, the widely published exam listing states:

| Item | Published value used by this simulation |
| --- | --- |
| Exam | Java SE 21 Developer Professional |
| Code | `1Z0-830` |
| Questions | 50 |
| Duration | 120 minutes |
| Passing score | 68% |
| Question style | Multiple choice, including multiple-selection questions |

Do not treat this table as a purchase guarantee. Confirm the current question count, duration, passing score, delivery method, language, price, tax, local currency, identification requirements, and policies on the live listing.

## Buying and Scheduling the Exam

Oracle currently describes the purchase as an **Exam Attempt** associated with an Oracle MyLearn account through an Oracle Exam Learning Subscription. People often call this a voucher, but use Oracle's current product terminology when purchasing.

1. Create or sign in to the Oracle account that will own the certification record. Use your legal first and last name exactly as they appear on the identification you will present.
2. Open the official `1Z0-830` listing and select the purchase or exam-attempt route offered for your country.
3. Buy only from Oracle or an Oracle-authorized reseller. Oracle warns that counterfeit or unauthorized subscriptions can lead to sanctions and will not be reimbursed.
4. Verify price and currency immediately before payment. Oracle's pricing policy explains that Oracle University and Pearson VUE currencies can differ by country; do not rely on an old USD screenshot or a converted blog price.
5. After the attempt appears in MyLearn, schedule the exam from the account. Confirm the delivery provider and whether the appointment is online-proctored or test-center delivered.
6. Oracle currently says an exam attempt must be used within its subscription validity and its certification overview says candidates have six months to take the exam. Your account's displayed expiration date controls.
7. Save purchase and appointment confirmations. Check the time zone, check-in time, identification name, delivery method, and system requirements.
8. Oracle currently requires cancellation or rescheduling at least 24 hours before the appointment. Missing that deadline risks forfeiting the attempt.

Policies differ for exams delivered by Oracle University and Pearson VUE. Follow the instructions in the actual confirmation email and registration page.

## Online Proctoring Is Strict

Treat the real online exam as a controlled testing room, not an ordinary video call.

Oracle's current exam-preparation guidance for Oracle University delivery requires a supported computer and browser, administrator rights, at least 8 GB RAM, one display, a working webcam and microphone, and a reliable connection of at least 3 Mb/s upload and download with ping below 100 ms. It prohibits VPNs, proxies, mobile hotspots, and phone tethering. Run the official readiness check on the same computer, network, browser, camera, microphone, room, and desk you will use.

Oracle's current guidance says to check in at least 30 minutes early and warns that late candidates may not be admitted. Your government-issued identification must meet the rules in effect on exam day, and the registration name must match it exactly.

Under Oracle's current Oracle University delivery guidance, during the exam:

- Be the only person in the room. No other voice should be heard.
- Do not speak, read questions aloud, whisper, or talk to anyone.
- Keep your face, mouth, hands, and work area visible as directed. Do not obstruct the camera or close its shutter.
- Keep the microphone on and remain audible to the proctor.
- Do not look off-screen or consult another screen, notes, books, electronics, or other materials.
- Do not use a phone, watch, tablet, second monitor, recording tool, screenshot tool, AI system, or search engine.
- Paper and pens are currently prohibited for this real Oracle University exam delivery; use only the digital whiteboard provided by the exam platform.
- Do not leave your seat unless the live rules and proctor explicitly permit it.

A connection loss can interrupt or terminate a session and may require support investigation. Speaking, covering the camera view, repeated off-screen attention, another person or voice, or prohibited materials can trigger a warning, termination, loss of the attempt, score revocation, or further sanctions. Oracle does not describe every incident as one automatic outcome, so follow the proctor immediately and use the official support process if a genuine technical incident occurs.

The safest preparation is severe: private room, closed door, cleared desk, stable wired connection where available, powered computer, disabled notifications, household silence, and no reason to move away from the screen.

## Enthuware Exam Simulator

Enthuware is an independent third-party practice provider, not Oracle. Its current `JD+ V21` product for `1Z0-830` advertises more than 1,200 original questions across 20 mock exams, detailed explanations, objective-wise and custom tests, comparative scores, and both ETS Viewer desktop and web access. A trial is available.

Use it after learning the material, not as a substitute for learning. Take several standard mock exams in one uninterrupted sitting, review every uncertain question, and track objective-level weaknesses. Purchase only from Enthuware's official site and verify its current price, license, platform requirements, and refund terms yourself.

Never use brain dumps or material claiming to reproduce live Oracle questions. Oracle treats obtaining, using, or sharing real exam content as misconduct.

## Simulation Timing

Set a visible timer for **120 minutes** before reading Question 1.

The average budget is:

$$
\frac{120\text{ minutes}}{50\text{ questions}} = 2.4\text{ minutes} = 2\text{ minutes }24\text{ seconds per question}
$$

Average time is not a command to spend exactly 2:24 on each question. Use checkpoints:

| Elapsed time | Target progress | Questions remaining |
| --- | --- | --- |
| 24 minutes | Finish Question 10 | 40 |
| 48 minutes | Finish Question 20 | 30 |
| 72 minutes | Finish Question 30 | 20 |
| 96 minutes | Finish Question 40 | 10 |
| 110 minutes | Finish first pass | Review marked questions |
| 120 minutes | Stop | 0 |

If a question consumes more than about four minutes on the first pass, record a tentative answer, mark it, and continue. One hard question must not take the time of three ordinary questions.

## Simulation Rules

This quiz must be taken in **one sitting**. Do not divide it across lunch breaks, evenings, or study sessions.

1. Reserve 135 uninterrupted minutes: setup plus the 120-minute timed attempt.
2. Sit at a desk with water and permitted comfort needs handled beforehand.
3. Use paper only for this practice simulation. Number it 1 through 50 and record letters clearly. The real online exam prohibits paper.
4. Start the timer before reading Question 1.
5. Do not compile code, run JShell, open course units, search the web, or ask AI during the attempt.
6. Remain seated until Question 50 is answered or the timer expires. Do not pause the timer.
7. For a question marked **Choose two** or **Choose three**, selecting the wrong number is incorrect.
8. When time expires, stop immediately. Record the last question reached and whether every question has a choice.

This is deliberate endurance practice. Standing up, checking one rule, or finishing tomorrow destroys the pacing measurement.

## Oracle Code-Fragment Assumptions

Unless a question explicitly tests one of these details:

- Assume omitted imports exist.
- Assume omitted filenames and directory layouts are valid.
- Assume supporting declarations described in comments exist and are valid.
- Treat visual line wrapping as display wrapping, not a source newline.
- Assume code runs with Java 21 without preview features.
- Evaluate only the shown code and stated conditions.

Do not excuse errors actually shown. Syntax, type, access, exception, module, and runtime rules still apply.

## A Four-Pass Method

1. **Compilation:** Check syntax, scope, accessibility, definite assignment, exhaustiveness, and checked exceptions.
2. **Types:** Resolve overloads, conversions, generics, target types, casts, and pattern-variable scope.
3. **Execution:** Trace initialization, control flow, mutation, exceptions, resource closing, and concurrency guarantees.
4. **API contracts:** Apply the exact collection, stream, date-time, I/O, JDBC, localization, and module behavior.

Do not calculate output for code that fails compilation.

## Quiz

**Stop here until the room is ready, the paper is numbered, and the 120-minute timer is running. Do not open the [mock exam answer guide](mock-exam-ansers.md) until the timer has stopped and every choice is final.**

### Question 1

What is the output?

```java
public class Test {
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

### Question 2

Choose two. Which declarations compile inside a method?

- [ ] A. `var first = null;`
- [ ] B. `var second = new int[] {1, 2};`
- [ ] C. `var third = {1, 2};`
- [ ] D. `var fourth = (String) null;`
- [ ] E. `var fifth; fifth = 5;`

### Question 3

What is printed?

```java
String a = "shop";
String b = "sh" + "op";
String c = "sh";
c += "op";
String d = c.intern();
System.out.println((a == b) + ":" + (a == c) + ":" + (a == d));
```

- [ ] A. `true:true:true`
- [ ] B. `true:false:true`
- [ ] C. `false:false:true`
- [ ] D. `true:false:false`
- [ ] E. The code throws an exception.

### Question 4

Choose two. Which replacements for `TYPE` allow the code to compile?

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

### Question 5

What happens?

```java
static void run() {
    int n;
    int[] probe = new int[0];
    try {
        n = 10;
    } finally {
        if (probe.length >= 0) n = 20;
    }
    System.out.println(n);
}
```

- [ ] A. It always prints `10`.
- [ ] B. It always prints `20`.
- [ ] C. It may print `10` or `20`.
- [ ] D. It does not compile because `n` might not have been initialized.
- [ ] E. It throws `IllegalStateException`.

### Question 6

Choose four. Which calls compile?

```java
static void price(long value) {}
static void price(Integer value) {}
static void price(int... value) {}

short s = 4;
```

- [ ] A. `price(s);`
- [ ] B. `price(4);`
- [ ] C. `price(Integer.valueOf(4));`
- [ ] D. `price();`
- [ ] E. Exactly one call compiles.

### Question 7

What is printed?

```java
class Parent {
    String label = "P";
    String label() { return label; }
}
class Child extends Parent {
    String label = "C";
    String label() { return label; }
}
Parent value = new Child();
System.out.println(value.label + value.label());
```

- [ ] A. `PP`
- [ ] B. `PC`
- [ ] C. `CP`
- [ ] D. `CC`
- [ ] E. It does not compile.

### Question 8

Choose three. Which interface declarations compile independently?

- [ ] A. `interface A { private void x() {} }`
- [ ] B. `interface B { protected void x(); }`
- [ ] C. `interface C { static void x() {} }`
- [ ] D. `interface D { default static void x() {} }`
- [ ] E. `interface E { private static void x() {} }`

### Question 9

What happens?

```java
record Item(String sku, int count) {
    Item {
        sku = sku.strip();
        if (count < 1) throw new IllegalArgumentException();
    }
    Item(String sku) {
        this(sku, 1);
    }
}
System.out.println(new Item(" X ").sku());
```

- [ ] A. It prints ` X `.
- [ ] B. It prints `X`.
- [ ] C. It does not compile because compact constructors cannot reassign parameters.
- [ ] D. It does not compile because records cannot overload constructors.
- [ ] E. It throws `IllegalArgumentException`.

### Question 10

Choose two. Given these declarations, which statements compile?

```java
sealed interface Result permits Ok, Problem {}
record Ok(int value) implements Result {}
final class Problem implements Result {}
```

- [ ] A. `if (r instanceof Ok(int n) && n > 0) System.out.println(n);`
- [ ] B. `if (r instanceof Ok(int n) || n > 0) System.out.println(n);`
- [ ] C. `var text = switch (r) { case Ok(int n) -> "" + n; case Problem p -> "bad"; };`
- [ ] D. `var text = switch (r) { case Result x -> "any"; case Ok o -> "ok"; };`
- [ ] E. A `default` label is mandatory for every switch over a sealed type.

### Question 11

What is printed?

```java
class Base {
    Base() { print(); }
    void print() { System.out.print("B"); }
}
class Derived extends Base {
    int value = 7;
    void print() { System.out.print(value); }
}
new Derived().print();
```

- [ ] A. `B7`
- [ ] B. `07`
- [ ] C. `77`
- [ ] D. `0B7`
- [ ] E. It throws `NullPointerException`.

### Question 12

Choose two. Which statements about `equals` and `hashCode` are correct?

- [ ] A. Equal objects must have equal hash codes.
- [ ] B. Unequal objects must have unequal hash codes.
- [ ] C. Overriding `hashCode` alone changes `Object.equals` to value equality.
- [ ] D. A mutable field used by both methods can make a key unreachable in a `HashMap` after mutation.
- [ ] E. `TreeSet` always calls `hashCode` before comparing elements.

### Question 13

What is the output?

```java
int[] a = {1, 2, 3};
int[] b = a.clone();
b[1] = 9;
Object[] values = {a, b};
System.out.println(((int[]) values[0])[1] + ":" + ((int[]) values[1])[1]);
```

- [ ] A. `2:2`
- [ ] B. `2:9`
- [ ] C. `9:9`
- [ ] D. It throws `ClassCastException`.
- [ ] E. It does not compile.

### Question 14

Choose three. Which lines compile when placed at `INSERT`?

```java
List<? extends Number> source = List.of(1, 2.0);
List<? super Integer> target = new ArrayList<Number>();
// INSERT
```

- [ ] A. `Number n = source.get(0);`
- [ ] B. `source.add(3);`
- [ ] C. `target.add(3);`
- [ ] D. `Integer i = target.get(0);`
- [ ] E. `Object o = target.get(0);`

### Question 15

What happens?

```java
List<Integer> values = new ArrayList<>(List.of(1, 2, 3));
values.remove(1);
values.remove(Integer.valueOf(3));
System.out.println(values);
```

- [ ] A. It prints `[1]`.
- [ ] B. It prints `[2]`.
- [ ] C. It prints `[1, 2]`.
- [ ] D. It throws `IndexOutOfBoundsException`.
- [ ] E. It does not compile due to ambiguous overloads.

### Question 16

Choose three. Which statements are guaranteed?

```java
Set<String> set = new TreeSet<>(Comparator.comparingInt(String::length));
set.add("AA");
set.add("BB");
set.add("C");
```

- [ ] A. `set.size()` is `2`.
- [ ] B. `set.contains("DD")` is `true`.
- [ ] C. Iteration order starts with a two-character string.
- [ ] D. `set.equals(Set.of("AA", "BB", "C"))` is `true`.
- [ ] E. The comparator is inconsistent with `String.equals`.

### Question 17

What is printed?

```java
Deque<Integer> deque = new ArrayDeque<>();
deque.offerFirst(2);
deque.push(1);
deque.offerLast(3);
System.out.println(deque.removeLast() + ":" + deque.pop() + ":" + deque.peek());
```

- [ ] A. `1:2:3`
- [ ] B. `3:1:2`
- [ ] C. `3:2:1`
- [ ] D. `2:1:3`
- [ ] E. It throws `NoSuchElementException`.

### Question 18

Choose two. Which map operations can invoke the supplied function when the key is present with a `null` value?

- [ ] A. `computeIfAbsent`
- [ ] B. `computeIfPresent`
- [ ] C. `putIfAbsent`
- [ ] D. `replaceAll`
- [ ] E. `getOrDefault`

### Question 19

What happens?

```java
var list = List.of("a", "b", "c");
var iterator = list.iterator();
System.out.print(iterator.next());
iterator.remove();
System.out.print(list.size());
```

- [ ] A. It prints `a2`.
- [ ] B. It prints `a3`.
- [ ] C. It prints `a`, then throws `UnsupportedOperationException`.
- [ ] D. It throws before printing anything.
- [ ] E. It does not compile.

### Question 20

Choose four. Which assignments compile?

```java
interface Check<T> { boolean test(T value); }
```

- [ ] A. `Check<String> a = String::isBlank;`
- [ ] B. `Check<String> b = value -> value.length();`
- [ ] C. `Predicate<String> c = String::isEmpty;`
- [ ] D. `Supplier<String> d = String::new;`
- [ ] E. `Function<String, Integer> e = String::length;`

### Question 21

What is printed?

```java
int factor = 2;
IntUnaryOperator op = x -> x * factor;
// factor = 3;
System.out.println(op.applyAsInt(4));
```

- [ ] A. `8`
- [ ] B. `12`
- [ ] C. The shown code does not compile because captured locals are never allowed.
- [ ] D. It compiles as shown; uncommenting the assignment has no effect on compilation.
- [ ] E. Uncommenting the assignment changes the output to `12`.

### Question 22

Choose two. Which method references can implement `BiFunction<String, String, Integer>`?

- [ ] A. `String::compareTo`
- [ ] B. `String::length`
- [ ] C. `Integer::parseInt`
- [ ] D. `String::indexOf`
- [ ] E. `StringBuilder::new`

### Question 23

What is the output?

```java
Stream<Integer> stream = Stream.of(3, 1, 2, 1)
        .distinct()
        .sorted()
        .peek(System.out::print);
System.out.print("A");
long count = stream.limit(2).count();
System.out.print(":" + count);
```

- [ ] A. `12A:2`
- [ ] B. `A12:2`
- [ ] C. `A:2`
- [ ] D. `A123:2`
- [ ] E. The stream has already been consumed before `count()`.

### Question 24

Choose two. Which reductions are guaranteed to produce the same result for sequential and parallel streams of positive integers?

- [ ] A. `reduce(0, Integer::sum)`
- [ ] B. `reduce(1, (a, b) -> a - b)`
- [ ] C. `reduce(1, (a, b) -> a * b)`
- [ ] D. `reduce("", (a, b) -> a + b, (a, b) -> b + a)` after mapping to strings
- [ ] E. `findAny()` always returns the first element.

### Question 25

What is the type and content of `result`?

```java
var result = Stream.of("ant", "bear", "cat")
        .collect(Collectors.groupingBy(
                String::length,
                Collectors.mapping(String::toUpperCase, Collectors.toSet())));
```

- [ ] A. `Map<Integer, List<String>>` containing lowercase strings
- [ ] B. `Map<Integer, Set<String>>` containing uppercase strings
- [ ] C. `Map<String, Set<Integer>>`
- [ ] D. `ConcurrentMap<Integer, String>`
- [ ] E. The code does not compile because downstream collectors cannot transform values.

### Question 26

Choose three. Which statements about this pipeline are correct?

```java
var result = Stream.of(1, 2, 3, 4)
        .parallel()
        .unordered()
        .takeWhile(n -> n < 3)
        .toList();
```

- [ ] A. `result` is unmodifiable.
- [ ] B. `result` is guaranteed to equal `[1, 2]`.
- [ ] C. `result` may contain only elements satisfying `n < 3`.
- [ ] D. Encounter-order removal can change how much work `takeWhile` returns.
- [ ] E. `toList()` guarantees an `ArrayList`.

### Question 27

What is printed?

```java
Optional<String> value = Optional.of("  ")
        .filter(s -> !s.isBlank())
        .or(() -> Optional.of("fallback"));
System.out.println(value.map(String::length).orElseThrow());
```

- [ ] A. `0`
- [ ] B. `2`
- [ ] C. `8`
- [ ] D. `fallback`
- [ ] E. It throws `NoSuchElementException`.

### Question 28

Choose two. Which statements are true?

```java
LocalDate date = LocalDate.of(2024, 2, 29);
var a = date.plusYears(1);
var b = Period.between(a, date);
```

- [ ] A. `a` is 2025-02-28.
- [ ] B. `a` is 2025-03-01.
- [ ] C. `b` is a negative period.
- [ ] D. `Period.between` includes time-of-day differences.
- [ ] E. `date` changes to 2025-02-28.

### Question 29

What is printed? Assume the Europe/Paris time-zone rules in the runtime database.

```java
var zone = ZoneId.of("Europe/Paris");
var time = ZonedDateTime.of(2024, 3, 31, 1, 30, 0, 0, zone);
System.out.println(time.plusHours(1).toLocalTime());
```

- [ ] A. `01:30`
- [ ] B. `02:30`
- [ ] C. `03:30`
- [ ] D. `04:30`
- [ ] E. It always throws `DateTimeException`.

### Question 30

Choose two. Which formatter calls can produce locale-dependent text?

- [ ] A. `DateTimeFormatter.ISO_LOCAL_DATE.format(date)`
- [ ] B. `DateTimeFormatter.ofLocalizedDate(FormatStyle.LONG).withLocale(locale).format(date)`
- [ ] C. `NumberFormat.getCurrencyInstance(locale).format(amount)`
- [ ] D. `Integer.toString(1_000)`
- [ ] E. `String.valueOf(true)`

### Question 31

Given `Store.properties` and `Store_fr.properties`, what happens when the requested locale is `fr_CA` and only the base bundle contains key `tax`?

- [ ] A. Bundle lookup fails because `Store_fr_CA.properties` is absent.
- [ ] B. The French bundle is selected and `tax` can fall back to the base bundle.
- [ ] C. Only `Store_fr_CA.properties` may supply any key.
- [ ] D. The default locale is always selected before `fr`.
- [ ] E. Parent bundle lookup applies only to class-based bundles.

### Question 32

What is printed?

```java
class Door implements AutoCloseable {
    private final String name;
    Door(String name) { this.name = name; }
    public void close() { System.out.print(name); }
}
try (var a = new Door("A"); var b = new Door("B")) {
    System.out.print("T");
}
```

- [ ] A. `TAB`
- [ ] B. `TBA`
- [ ] C. `ABT`
- [ ] D. `BAT`
- [ ] E. The resource order is unspecified.

### Question 33

Choose two. A try body throws exception `X`; then `close()` for the second resource throws `Y`, and `close()` for the first throws `Z`. Which are true?

- [ ] A. `X` is the primary exception.
- [ ] B. `Z` replaces every earlier exception.
- [ ] C. `Y` and `Z` are suppressed on `X` in that order.
- [ ] D. Suppressed exceptions are available from `getCause()`.
- [ ] E. Resources close in declaration order.

### Question 34

What happens?

```java
static int read() {
    try {
        return 1;
    } finally {
        return 2;
    }
}
System.out.println(read());
```

- [ ] A. It prints `1`.
- [ ] B. It prints `2`.
- [ ] C. It does not compile because `finally` cannot return.
- [ ] D. It throws `IllegalStateException`.
- [ ] E. The result is unspecified.

### Question 35

Choose three. Which operations follow symbolic links by default?

- [ ] A. `Files.isSameFile(path1, path2)` when resolving existing paths
- [ ] B. `Files.readAttributes(path, BasicFileAttributes.class)`
- [ ] C. `Files.delete(symbolicLinkPath)` deletes the target rather than the link
- [ ] D. `Files.walk(path)` follows directory symbolic links automatically
- [ ] E. `Path.toRealPath()`

### Question 36

What is printed?

```java
var path = Path.of("orders", "..", "archive", ".", "x.txt");
System.out.println(path.normalize().getNameCount());
```

- [ ] A. `1`
- [ ] B. `2`
- [ ] C. `3`
- [ ] D. `5`
- [ ] E. The path must exist or an exception is thrown.

### Question 37

Choose two. Which statements about object serialization are correct?

- [ ] A. Static fields are part of each object's default serialized state.
- [ ] B. A non-transient field's object must be serializable when reached during writing.
- [ ] C. Constructors of serializable classes always run during deserialization.
- [ ] D. The first non-serializable superclass's no-argument constructor participates during deserialization.
- [ ] E. `serialVersionUID` is required syntactically for compilation.

### Question 38

What happens when this code reads a text file containing `A\r\nB\n`?

```java
try (var lines = Files.lines(path)) {
    System.out.println(lines.mapToInt(String::length).sum());
}
```

- [ ] A. It prints `2`.
- [ ] B. It prints `3` because one carriage return remains.
- [ ] C. It prints `4` because line terminators are included.
- [ ] D. It throws because the stream cannot be closed explicitly.
- [ ] E. The result depends on the host line separator.

### Question 39

Choose two. Which statements establish a happens-before relationship?

- [ ] A. A successful call to `Thread.start()` before actions in the started thread
- [ ] B. All writes by a thread before another thread successfully returns from `join()` on it
- [ ] C. Two unsynchronized reads of the same ordinary field
- [ ] D. Calling `Thread.yield()` before reading a field
- [ ] E. Merely placing two tasks in the same executor

### Question 40

What values may be printed under the Java Memory Model?

```java
class Box {
    int data;
    volatile boolean ready;
}
Box box = new Box();
// Thread 1:
box.data = 42;
box.ready = true;
// Thread 2, after it observes box.ready == true:
System.out.println(box.data);
```

- [ ] A. Only `0`
- [ ] B. Only `42`
- [ ] C. Either `0` or `42`
- [ ] D. Any integer
- [ ] E. The code cannot compile because fields are shared.

### Question 41

Choose three. Which statements about executors are correct?

- [ ] A. `execute(Runnable)` has no `Future` result.
- [ ] B. `submit(Callable<T>)` returns `Future<T>`.
- [ ] C. An exception from a submitted task is rethrown directly by `submit` on the submitting thread.
- [ ] D. `Future.get()` can wrap task failure in `ExecutionException`.
- [ ] E. `shutdown()` interrupts every running task immediately.

### Question 42

What happens?

```java
try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
    Future<String> future = executor.submit(() -> "done");
    System.out.println(future.get());
}
```

- [ ] A. It prints `done` and closing waits for submitted tasks to finish.
- [ ] B. It does not compile because executors are not `AutoCloseable` in Java 21.
- [ ] C. It always prints before the task starts.
- [ ] D. It creates one platform thread pool of fixed size.
- [ ] E. `future.get()` returns `null` for every `Callable`.

### Question 43

Choose two. Which changes can make a compound `count++` operation safe when multiple threads share the counter?

- [ ] A. Declare `count` volatile and make no other change.
- [ ] B. Guard every access participating in the invariant with the same lock.
- [ ] C. Replace it with `AtomicInteger.incrementAndGet()`.
- [ ] D. Call `Thread.onSpinWait()` before incrementing.
- [ ] E. Store the counter in an ordinary one-element array.

### Question 44

Given these descriptors, which statement is correct?

```java
module shop.api {
    exports shop.model to shop.app;
    opens shop.model to shop.mapper;
}
module shop.app {
    requires shop.api;
}
```

- [ ] A. `shop.app` can compile ordinary access to public `shop.model` types.
- [ ] B. `shop.app` gains deep reflection into private model fields.
- [ ] C. `shop.mapper` can import model types solely because the package is open to it.
- [ ] D. Every module can import `shop.model`.
- [ ] E. `opens` makes `requires shop.api` unnecessary for all operations.

### Question 45

Choose three. Which service statements are correct for named modules?

- [ ] A. A consumer declares `uses service.Type`.
- [ ] B. A provider declares `provides service.Type with impl.Type`.
- [ ] C. The consumer must require each provider implementation module.
- [ ] D. A provider implementation package need not be exported solely for service loading.
- [ ] E. Provider order from `ServiceLoader` is a portable priority mechanism.

### Question 46

What does this descriptor relationship mean?

```java
module reports.api {
    requires transitive data.api;
    exports reports.api;
}
module reports.app {
    requires reports.api;
}
```

- [ ] A. `reports.app` reads `data.api` through the transitive edge.
- [ ] B. `data.api` reads `reports.app`.
- [ ] C. Classes from `data.api` are copied into `reports.api`.
- [ ] D. Every package in `data.api` is exported automatically.
- [ ] E. `reports.api` becomes an automatic module.

### Question 47

Choose two. Which JDBC statements are correct?

- [ ] A. `PreparedStatement` parameter indexes begin at zero.
- [ ] B. `executeQuery()` is intended for statements producing a `ResultSet`.
- [ ] C. A new connection commonly begins in auto-commit mode unless configured otherwise.
- [ ] D. Calling `rollback()` commits pending changes before undoing them.
- [ ] E. Closing a `ResultSet` always closes every `Connection` in the application.

### Question 48

What is the most likely outcome?

```java
connection.setAutoCommit(false);
try (PreparedStatement first = connection.prepareStatement(
        "update inventory set quantity = quantity - 1 where sku = ?");
     PreparedStatement second = connection.prepareStatement(
        "insert into audit_log(sku) values (?)")) {
    first.setString(1, "A-1");
    first.executeUpdate();
    second.setString(1, "A-1");
    second.executeUpdate();
    connection.commit();
} catch (SQLException exception) {
    connection.rollback();
    throw exception;
}
```

- [ ] A. Each update commits immediately despite `setAutoCommit(false)`.
- [ ] B. Both successful statements commit together; an SQL failure before commit reaches rollback.
- [ ] C. `PreparedStatement` cannot be used in a transaction.
- [ ] D. `commit()` must be called before executing statements.
- [ ] E. Parameter index `1` causes an exception because indexes start at zero.

### Question 49

Choose two. Which statements about this annotation are correct?

```java
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE, ElementType.METHOD})
public @interface Audit {
    String value();
    int level() default 1;
}
```

- [ ] A. `@Audit("order")` is valid on a class.
- [ ] B. `@Audit(value="order", level=2)` is valid on a method.
- [ ] C. `@Audit` is valid because every element has a default.
- [ ] D. Runtime reflection cannot read it.
- [ ] E. It is automatically inherited by subclasses.

### Question 50

Choose three. Which statements about this program are correct?

```java
record Order(String id, int total) {}

var totals = Stream.of(
        new Order("A", 100),
        new Order("B", 200),
        new Order("A", 300))
    .collect(Collectors.toMap(
        Order::id,
        Order::total,
        Integer::sum,
        TreeMap::new));

var entry = totals.firstEntry();
var text = switch (entry.getValue()) {
    case Integer value when value > 300 -> entry.getKey() + ":high";
    default -> entry.getKey() + ":" + entry.getValue();
};
System.out.println(text);
```

- [ ] A. Duplicate key `A` is merged to value `400`.
- [ ] B. The supplied map is sorted by key.
- [ ] C. The switch prints `A:high`.
- [ ] D. The switch is non-exhaustive and fails compilation.
- [ ] E. `toMap` always returns `HashMap`, ignoring its map supplier.

## Debugging

Do not inspect answers while the timer is running. After stopping, write this attempt record before using any tool:

```text
date:
elapsed time:
last question reached on first pass:
unanswered questions:
questions marked uncertain:
confidence from 1 to 5:
```

After the simulation is finished, compare the paper choices with the [mock exam answer guide](mock-exam-ansers.md). Read every option explanation, including questions answered correctly by guessing. Use AI only **after** this comparison when another explanation, transfer example, or knowledge-gap plan would help.

Give the AI the original question, every option, and your recorded choice. Use this review prompt:

```text
This is an original practice question from my local Java 21 course, not a live
certification question. Solve it under Java 21 without preview features.

1. State the correct option or options.
2. Prove compilation or non-compilation before discussing runtime output.
3. Trace the relevant types, evaluation order, state, and API contracts.
4. Explain why every other option is wrong.
5. Name the exact knowledge gap exposed by my choice.
6. Give me a short study plan and one new transfer question without its answer.

Question: [paste question]
My answer: [paste your recorded answer]
```

Require citations to Java SE 21 API documentation or the Java Language Specification when an explanation seems uncertain. Ask the AI to compile a minimal reproduction only after it has predicted the result. AI can be wrong; verify disputed answers with primary documentation and a Java 21 compiler.

Never send AI any question remembered, copied, photographed, or reconstructed from a real certification exam. Oracle prohibits sharing exam content. This instruction applies only to the original simulation in this unit and other legitimate practice material.

Score each question as one point only when the complete selected set is correct. With 50 questions, a raw 68% practice threshold is 34 correct answers. Treat that only as a planning reference: Oracle scoring and current passing requirements are authoritative, and barely crossing a mock threshold is not a comfortable readiness margin.

Create a gap table:

| Question | My choice | Correct choice | Rule missed | Owning unit | Repair completed |
| --- | --- | --- | --- | --- | --- |

Classify each miss as one of:

- Rule unknown
- Rule confused with a neighboring rule
- Compilation checked too late
- API contract guessed
- Trace error
- Multiple-selection instruction missed
- Time-pressure error

Retake this exact simulation only after enough time has passed that you are solving rules rather than remembering letters. Use fresh Enthuware or other legitimate original mocks for better readiness measurement.

## Practice Lab

Complete the post-exam review as seriously as the timed sitting.

1. Record elapsed time and checkpoint performance before checking any answers.
2. Ask AI for one question at a time using the review prompt. Keep your paper answer visible and do not silently revise history.
3. Verify every disputed explanation with Java 21 documentation or a minimal compiler experiment.
4. Calculate raw score, unanswered count, changed-answer count, and average seconds per completed question.
5. Group misses by objective and link each gap to its teaching unit.
6. For every missed or guessed question, write the governing rule from memory and solve one new transfer problem.
7. Repeat focused study until you can explain the rule without options in front of you.
8. Take a different full-length mock in one uninterrupted 120-minute sitting. Do not use this simulation's remembered answers as evidence of readiness.
9. Before buying or scheduling, revisit Oracle's live exam listing, program guidelines, exam-preparation page, readiness check, and identification rules.
10. Before the real appointment, perform a complete room and system rehearsal at the same time of day and on the same network and equipment.

Your final readiness record should contain at least three recent full sittings, stable passing margins rather than one lucky score, no recurring domain below target, and a tested exam environment.