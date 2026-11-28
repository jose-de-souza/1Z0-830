[Index](../README.md) | Previous: [18 Exception Basics](../18-exception-basics/unit-18.md) | Next: [20 Arrays](../20-arrays/unit-20.md)

# Try-With-Resources

| | |
| --- | --- |
| Exam objective | Handling Exceptions: handle exceptions using `try`/`catch`/`finally`, try-with-resources, and multi-catch blocks, including custom exceptions. |
| Prerequisites | [Unit 18](../18-exception-basics/unit-18.md) (`try`, `catch`, `finally`, checked exceptions) and [Unit 14](../14-abstract-classes-and-interfaces/unit-14.md) (interfaces). |
| Study time | About 3.5 hours: 1 hour of reading, 1.5 hours for the quiz, 1 hour for the lab. |

## Goal

After this unit you can read any try-with-resources statement and say in which order its resources are opened and closed, and where the `catch` and `finally` blocks come in that order. You can say which exception the caller receives when the body fails, when closing fails, and when both fail, and where the other exceptions are kept. You can say which headers the compiler rejects, and you can write a resource class of your own.

## First Mental Model

A resource is something a program borrows and has to give back: a file, a network connection, a database transaction. Giving it back is a call to `close()`. The problem is to make that call happen on every path out of the code, including the paths through exceptions.

Unit 18 did it with `finally`, and Trap 9 of that unit showed the weakness: when the work fails and closing fails too, the second exception replaces the first, and the real cause is gone.

A try-with-resources statement takes over the closing. You declare the resources in parentheses after `try`. When the block ends, in whichever way, Java closes them for you, the last one first. If closing fails after the block has already failed, the exception of the block stays the one that is thrown, and the exception from `close()` is attached to it.

## Vocabulary

| Term | Meaning |
| --- | --- |
| resource | An object whose class implements `AutoCloseable` and which is declared in the header of a `try` statement. |
| header | The parentheses after `try`, also called the resource specification. |
| `AutoCloseable` | The interface in `java.lang` with the single method `void close() throws Exception`. |
| `Closeable` | An interface in `java.io` that extends `AutoCloseable`; its `close()` declares `IOException`. |
| body | The block of the `try` statement. |
| primary exception | The exception that the statement throws to its surroundings. |
| suppressed exception | An exception from `close()` that was attached to the primary exception instead of being thrown. |
| effectively final | Said of a variable that is assigned exactly once, without being declared `final` (Unit 8). |

## Run This Unit

Open a terminal in this folder. The main example exports orders. `ExportSession` and `OrderExportWriter` are the two resources; each can be told to fail when it is closed. `OrderExportService` uses them in three methods, and `OrderResourceApplication` runs the three and prints what it catches.

```sh
javac --release 21 -Xlint:all -Werror ExportSession.java OrderExportWriter.java OrderExportService.java OrderResourceApplication.java
java OrderResourceApplication
```

Expected output:

```text
open writer: daily.csv
write order: ORD-170
close writer: daily.csv
open session: warehouse
open writer: failed.csv
write order: ORD-171
close writer: failed.csv
close session: warehouse
body path primary: export body failed: ORD-171
body path suppressed: writer close failed: failed.csv
body path suppressed: session close failed: warehouse
open session: archive
open writer: archive.csv
write order: ORD-172
close writer: archive.csv
close session: archive
close path primary: writer close failed: archive.csv
close path suppressed: session close failed: archive
```

The [Worked Trace](#worked-trace) follows the three parts.

## Declaring a Resource

**Rule: a variable declared in the header of a `try` statement must have a type that implements `AutoCloseable`; Java calls its `close()` method when the body ends, however it ends.**

`ResourceBasics.java` has a small resource class that prints what happens to it:

```java
static class Channel implements AutoCloseable {
    private final String name;

    Channel(String name) {
        this.name = name;
        System.out.println("open " + name);
    }

    void send(String text) {
        System.out.println(name + " sends " + text);
    }

    @Override
    public void close() {
        System.out.println("close " + name);
    }
}
```

and uses it:

```java
try (Channel orders = new Channel("orders")) {
    orders.send("O-1");
}
System.out.println("after the first statement");
```

Nobody calls `close()` here, and still `close orders` is printed before `after the first statement`.

What to know about the header:

- This form of `try` needs neither `catch` nor `finally`. A plain `try` block needs at least one of them.
- The variable exists in the rest of the header and in the body. It does not exist in the `catch` blocks, in the `finally` block or after the statement.
- The variable is implicitly final. Assigning to it in the body is a compile error.
- `var` is allowed: `try (var orders = new Channel("orders"))`.
- Several resources are separated by semicolons. A semicolon after the last one is allowed and means nothing.
- The type must be known to the compiler as an `AutoCloseable`. A class that happens to have a `close()` method does not qualify, and neither do `String` or `StringBuilder`.

## Closing Order

**Rule: resources are opened from left to right and closed in the opposite order; all of them are closed before any `catch` block or the `finally` block of the same statement runs.**

```java
try (Channel stock = new Channel("stock"); Channel audit = new Channel("audit")) {
    stock.send("S-1");
    audit.send("A-1");
}
```

`audit` was opened last and is closed first. The reason for the order is that a later resource may depend on an earlier one, as a writer depends on the connection it writes to.

The third statement in the file has all the parts:

```java
try (Channel mail = new Channel("mail")) {
    mail.send("M-1");
    throw new IllegalStateException("mail server is down");
} catch (IllegalStateException problem) {
    System.out.println("catch: " + problem.getMessage());
} finally {
    System.out.println("finally");
}
```

The order is: body, `close`, `catch`, `finally`. By the time the handler runs, the resource is closed, which is also why the handler cannot see the variable. The picture to keep is that the header and the body form an inner statement of their own, and the `catch` and `finally` blocks stand around it.

```sh
javac --release 21 -Xlint:all -Werror ResourceBasics.java
java ResourceBasics
```

Expected output:

```text
open orders
orders sends O-1
close orders
after the first statement
open stock
open audit
stock sends S-1
audit sends A-1
close audit
close stock
after the second statement
open mail
mail sends M-1
close mail
catch: mail server is down
finally
```

## A Resource Declared Earlier

*Since Java 9.*

**Rule: the header may name a variable that already exists, if that variable is final or effectively final.**

`ExistingVariable.java`:

```java
Channel orders = new Channel("orders");
final Channel audit = new Channel("audit");
try (orders; audit; Channel mail = new Channel("mail")) {
    orders.send("O-1");
    audit.send("A-1");
    mail.send("M-1");
}
```

The three forms can be mixed, and the closing order is still the reverse of the order in the header: `mail`, `audit`, `orders`.

This form has a consequence that the declaring form does not have. The variable is still in scope after the statement, and it refers to an object that has been closed:

```java
try {
    orders.send("O-2");
} catch (IllegalStateException problem) {
    System.out.println("after the statement: " + problem.getMessage());
}
```

Whether using a closed object fails depends on the class; this `Channel` checks and throws. A variable that is assigned a second time anywhere in the method, before or after the statement, is not effectively final and cannot be used in the header.

```sh
javac --release 21 -Xlint:all -Werror ExistingVariable.java
java ExistingVariable
```

Expected output:

```text
orders sends O-1
audit sends A-1
mail sends M-1
close mail
close audit
close orders
after the statement: orders is closed
```

## Suppressed Exceptions

**Rule: when the body throws and `close()` throws as well, the exception of the body is the one that is thrown; each exception from `close()` is added to it as a suppressed exception.**

`SuppressedFailures.java` has a resource whose `close()` always fails. A small method prints an exception and what is attached to it:

```java
static void report(String label, Exception problem) {
    System.out.println(label + ": " + problem.getMessage());
    for (Throwable suppressed : problem.getSuppressed()) {
        System.out.println("  suppressed: " + suppressed.getMessage());
    }
}
```

`getSuppressed()` returns an array. It is empty, never `null`, when nothing was suppressed.

First case, everything fails:

```java
try (Flaky first = new Flaky("first"); Flaky second = new Flaky("second")) {
    first.use();
    second.use();
    throw new IllegalArgumentException("body failed");
} catch (RuntimeException problem) {
    report("body and both closes fail", problem);
}
```

Both resources are closed although the body failed and although the first `close()` failed too: one failing `close()` does not stop the others. The handler receives `body failed`, with two suppressed exceptions in the order in which they occurred, `second` before `first`.

**Rule: when the body ends normally and `close()` throws, the first exception from `close()` is the primary one, and later ones are suppressed on it.**

The second statement in the file is the same without the `throw`. The handler receives `close second failed`, with `close first failed` suppressed on it.

The third case is the old way, for comparison:

```java
Flaky manual = new Flaky("manual");
try {
    try {
        manual.use();
        throw new IllegalArgumentException("body failed");
    } finally {
        manual.close();
    }
} catch (RuntimeException problem) {
    report("closed in finally", problem);
}
```

Here the handler receives `close manual failed` and nothing else. `body failed` is lost, by the rule of Unit 18 that an exception from `finally` replaces the pending one.

Suppression concerns only the automatic calls to `close()`. An exception thrown in a `catch` or `finally` block of a try-with-resources statement behaves as in Unit 18: it replaces.

```sh
javac --release 21 -Xlint:all -Werror SuppressedFailures.java
java SuppressedFailures
```

Expected output:

```text
use first
use second
close second
close first
body and both closes fail: body failed
  suppressed: close second failed
  suppressed: close first failed
use first
use second
close second
close first
only the closes fail: close second failed
  suppressed: close first failed
use manual
close manual
closed in finally: close manual failed
```

## What the Statement Does for You

**Rule: a try-with-resources statement behaves like a `try` block with a `finally` block that closes the resource, skips `null`, and attaches an exception from `close()` to the exception of the body if there is one.**

Nothing in the statement is magic. `WrittenByHand.java` has the same method twice. Once with the statement:

```java
static void automatic(boolean bodyFails) {
    try (Flaky flaky = new Flaky()) {
        work(flaky, bodyFails);
    }
}
```

and once with everything written out:

```java
static void byHand(boolean bodyFails) {
    Flaky flaky = new Flaky();
    Throwable primary = null;
    try {
        work(flaky, bodyFails);
    } catch (Throwable problem) {
        primary = problem;
        throw problem;
    } finally {
        if (flaky != null) {
            if (primary != null) {
                try {
                    flaky.close();
                } catch (Throwable fromClose) {
                    primary.addSuppressed(fromClose);
                }
            } else {
                flaky.close();
            }
        }
    }
}
```

Read the long version once, slowly; every rule of this unit is a line of it. The resource is created before the `try` block, so a constructor that fails is not followed by a call to `close()`. The handler remembers the exception of the body and throws it again, which is the rethrow from Unit 18. The `finally` block skips `null`. If there is a remembered exception, a failure of `close()` is caught and added with `addSuppressed`; if there is none, `close()` is called without protection, and its exception simply leaves the method.

With two resources, the second is such a construction nested in the body of the first, which gives the reverse closing order. And a `catch` or `finally` block that you write on the statement stands around all of it.

`addSuppressed` and `getSuppressed` are public methods of `Throwable`. You can call them yourself, as this file does.

```sh
javac --release 21 -Xlint:all -Werror WrittenByHand.java
java WrittenByHand
```

Expected output:

```text
automatic: body failed with Flaky, suppressed: 1
by hand:   body failed with Flaky, suppressed: 1
automatic: close failed, suppressed: 0
by hand:   close failed, suppressed: 0
```

## Opening Failures and null

**Rule: if opening a resource throws, the body does not run, and the resources that were already opened are closed, in reverse order; a resource that is `null` is skipped when closing.**

`ResourceEdges.java` has a resource whose constructor can fail:

```java
try (Feed prices = new Feed("prices", true); Feed stock = new Feed("stock", false)) {
    prices.read();
    stock.read();
} catch (IOException problem) {
    System.out.println("caught: " + problem.getMessage());
}
```

`prices` is opened. Opening `stock` throws. The body is skipped, `prices` is closed, and only then does the handler run. Java closes exactly the resources that were opened successfully.

A resource may be `null`:

```java
try (Feed none = null) {
    System.out.println("the body runs with " + none);
} catch (IOException problem) {
    System.out.println("not reached");
}
```

The body runs, and at the end Java does not call `close()` on `null`. There is no `NullPointerException`, unless the body itself uses the variable.

```sh
javac --release 21 -Xlint:all -Werror ResourceEdges.java
java ResourceEdges
```

Expected output:

```text
open prices
close prices
caught: cannot open stock
the body runs with null
no NullPointerException
```

## The close Method

**Rule: a checked exception that `close()` declares counts for "catch or declare", exactly as if the statement contained a call to `close()`.**

Look at the second statement of `ResourceEdges.java` again. Its body cannot throw `IOException`, and no constructor is called. The handler for `IOException` is legal, and necessary, only because `Feed.close()` declares it:

```java
@Override
public void close() throws IOException {
    System.out.println("close " + name);
}
```

The two interfaces differ in what `close()` declares:

| Interface | Package | `close()` declares | Notes |
| --- | --- | --- | --- |
| `AutoCloseable` | `java.lang` | `Exception` | Enough for try-with-resources. |
| `Closeable` | `java.io` | `IOException` | Extends `AutoCloseable`. Calling `close()` a second time must have no effect. |

Your own class overrides `close()`, and the rule for overriding from Unit 18 applies: it may declare fewer checked exceptions, or narrower ones. `Channel.close()` declares none, so a statement that uses a `Channel` needs no handler. A class that copies `throws Exception` from the interface forces every user of it to catch or declare `Exception`.

`close()` must be `public` in the implementing class, because interface methods are public (Unit 14).

## Exam Traps

Each trap is a file in [`traps/`](traps) that you can run with `java traps/Trap01.java`. The corrected version is next to it, as `Trap01Fixed.java`.

**Trap 1: a resource that is not `AutoCloseable`.**

```java
try (String text = "orders.csv") {
```

```text
error: incompatible types: try-with-resources not applicable to variable type
    (String cannot be converted to AutoCloseable)
```

Fix: an ordinary variable; a `String` has nothing to close.

**Trap 2: assigning to a resource.**

```java
try (Channel channel = new Channel("orders")) {
    channel.send("O-1");
    channel = new Channel("backup");
```

```text
error: auto-closeable resource channel may not be assigned
```

Fix: a second resource in the header.

**Trap 3: an existing variable that is not effectively final.**

```java
Channel channel = new Channel("orders");
channel = new Channel("backup");
try (channel) {
```

```text
error: variable channel used as a try-with-resources resource neither final nor effectively final
```

Fix: assign once.

**Trap 4: `close()` declares a checked exception that nobody handles.**

```java
@Override
public void close() throws Exception {
```

```java
public static void main(String[] args) {
    try (Box box = new Box()) {
        box.pack();
    }
}
```

```text
error: unreported exception Exception; must be caught or declared to be thrown
  exception thrown from implicit call to close() on resource variable 'box'
```

Fix: declare `close()` without the exception, or catch it, or declare it on `main`.

**Trap 5: the resource used in a handler.**

```java
try (Channel channel = new Channel("orders")) {
    channel.send("O-1");
    throw new IllegalStateException("failed");
} catch (IllegalStateException problem) {
    channel.send("retry");
}
```

```text
error: cannot find symbol
  symbol:   variable channel
```

Fix: a `try` statement inside the body, where the resource is still open.

**Trap 6: expecting the handler to run before the resource is closed.**

```java
try (Channel channel = new Channel("orders")) {
    channel.send("O-1");
    throw new IllegalStateException("failed");
} catch (IllegalStateException problem) {
    System.out.println("catch");
} finally {
    System.out.println("finally");
}
```

Prints `orders sends O-1`, `close orders`, `catch`, `finally`. Fix, if the handler must run first: again a `try` statement inside the body.

**Trap 7: returning a resource from its own statement.**

```java
static Channel connect() {
    try (Channel channel = new Channel("orders")) {
        channel.send("hello");
        return channel;
    }
}
```

The caller receives a channel that is already closed; its first `send` throws `IllegalStateException`. Fix: create the channel without the statement, and let the caller put it in a header.

**Trap 8: a comma between resources.**

```java
try (Channel orders = new Channel("orders"), Channel audit = new Channel("audit")) {
```

```text
error: ')' expected
```

Fix: a semicolon.

## Worked Trace

`OrderExportService.java` has three methods. The first uses the Java 9 form with one writer that closes without trouble:

```java
public void exportSuccessfully(String orderId) throws IOException {
    var writer = new OrderExportWriter("daily.csv", false);
    try (writer) {
        writer.write(orderId);
    }
}
```

The other two open a session and a writer that both fail on closing. They differ in one line: the body of the first one throws at its end.

```java
public void exportWithBodyFailure(String orderId) throws IOException {
    try (var session = new ExportSession("warehouse", true);
            var writer = new OrderExportWriter("failed.csv", true)) {
        writer.write(orderId, session);
        throw new IOException("export body failed: " + orderId);
    }
}
```

| Method | Body | Closing | What the caller receives |
| --- | --- | --- | --- |
| `exportSuccessfully` | writes `ORD-170` | the writer closes | nothing; the method returns |
| `exportWithBodyFailure` | writes `ORD-171`, then throws `export body failed` | the writer closes and throws; the session closes and throws | `export body failed`, with the writer's exception and the session's exception suppressed, in that order |
| `exportWithCloseFailure` | writes `ORD-172` and ends normally | the writer closes and throws; the session closes and throws | the writer's exception, with the session's exception suppressed |

In the output of the second and third method, read the order of the lines: both `close` lines come before the line that reports the primary exception. The handler in `OrderResourceApplication` runs after all closing is done.

The methods have no `catch` block. Each declares `throws IOException`, which covers the body and both `close()` methods. Without the declaration, `exportSuccessfully` would not compile, although nothing in it fails when it runs: `OrderExportWriter.close()` declares `IOException`.

## Quiz

Every question has a file in [`quiz/`](quiz). Decide on your answer first, then run the file, for example `java quiz/Q01.java`.

1. What does this code print? (Objective: Handling Exceptions)

```java
public class Q01 {
    static class Res implements AutoCloseable {
        private final String name;

        Res(String name) {
            this.name = name;
            System.out.print(name);
        }

        @Override
        public void close() {
            System.out.print(name.toLowerCase());
        }
    }

    public static void main(String[] args) {
        try (Res a = new Res("A"); Res b = new Res("B")) {
            System.out.print("1");
            if (a != b) {
                throw new IllegalStateException();
            }
            System.out.print("2");
        } catch (IllegalStateException problem) {
            System.out.print("3");
        } finally {
            System.out.print("4");
        }
        System.out.println("5");
    }
}
```

- [ ] A. `AB1ba345`
- [ ] B. `AB13ba45`
- [ ] C. `AB1ab345`
- [ ] D. `AB12ba45`
- [ ] E. `AB1ba34`

<details><summary>Show answer</summary>

A. The resources are opened in order: `A`, `B`. The body prints `1` and throws, since `a` and `b` are different objects. The resources are closed in reverse order, `b` then `a`, before the handler prints `3`. Then `finally` prints `4`, and the statement after it prints `5`. B runs the handler before closing. C closes in the order of opening. D lets the body finish. E stops after `finally`, although the exception was caught.

[Read more](#closing-order)
</details>

<br>

2. What does this code print? (Objective: Handling Exceptions)

```java
public class Q02 {
    static class Res implements AutoCloseable {
        private final String name;

        Res(String name) {
            this.name = name;
        }

        @Override
        public void close() {
            throw new IllegalStateException(name);
        }
    }

    public static void main(String[] args) {
        try (Res x = new Res("X"); Res y = new Res("Y"); Res z = new Res("Z")) {
            throw new RuntimeException("body " + (x != y) + (y != z));
        } catch (RuntimeException problem) {
            System.out.print(problem.getMessage() + ":");
            for (Throwable suppressed : problem.getSuppressed()) {
                System.out.print(" " + suppressed.getMessage());
            }
            System.out.println();
        }
    }
}
```

- [ ] A. `body truetrue: Z Y X`
- [ ] B. `body truetrue: X Y Z`
- [ ] C. `body truetrue:`
- [ ] D. `Z: Y X`
- [ ] E. `X: Y Z`

<details><summary>Show answer</summary>

A. The body throws, so its exception is the primary one. The three resources are then closed in reverse order, `z`, `y`, `x`; every `close()` throws, and each exception is added to the primary one in that order. B closes in the order of opening. C thinks the exceptions from `close()` are dropped. D and E let an exception from `close()` replace the one from the body, which is what `finally` would do, not this statement.

[Read more](#suppressed-exceptions)
</details>

<br>

3. Choose two. Which methods do not compile? (Objective: Handling Exceptions)

```java
public class Q03 {
    static class Res implements AutoCloseable {
        void use() {
        }

        @Override
        public void close() {
        }
    }

    static void one() {
        try (Res a = new Res(); Res b = new Res();) {
            a.use();
            b.use();
        }
    }

    static void two() {
        Res c = new Res();
        try (c) {
            c.use();
        }
    }

    static void three() {
        try (var d = new Res()) {
            d.use();
        }
    }

    static void four() {
        try (StringBuilder e = new StringBuilder()) {
            e.append("x");
        }
    }

    static void five() {
        try (Res f = new Res()) {
            f = new Res();
            f.use();
        }
    }

    static void six() {
        try (Res g = null) {
            System.out.println(g);
        }
    }

    public static void main(String[] args) {
        one();
        two();
        three();
        four();
        five();
        six();
    }
}
```

- [ ] A. `one`
- [ ] B. `two`
- [ ] C. `three`
- [ ] D. `four`
- [ ] E. `five`
- [ ] F. `six`

<details><summary>Show answer</summary>

D and E. `StringBuilder` does not implement `AutoCloseable`. In `five`, the resource variable is implicitly final and may not be assigned. `one` compiles: a semicolon after the last resource is allowed. `two` compiles: `c` is assigned once, so it is effectively final. `three` compiles: `var` is allowed in the header. `six` compiles: a resource may be `null`.

[Read more](#declaring-a-resource)
</details>

<br>

4. What does this code print? (Objective: Handling Exceptions)

```java
public class Q04 {
    static class Res implements AutoCloseable {
        private final String name;

        Res(String name) {
            this.name = name;
        }

        @Override
        public void close() {
            throw new IllegalStateException(name);
        }
    }

    public static void main(String[] args) {
        try (Res x = new Res("X"); Res y = new Res("Y")) {
            System.out.print("body " + (x != y) + " ");
        } catch (IllegalStateException problem) {
            System.out.println(problem.getMessage() + " " + problem.getSuppressed().length + " "
                    + problem.getSuppressed()[0].getMessage());
        }
    }
}
```

- [ ] A. `body true Y 1 X`
- [ ] B. `body true X 1 Y`
- [ ] C. `body true `, and nothing else: exceptions from `close()` are ignored when the body succeeds
- [ ] D. `body true Y 0 `, then an `ArrayIndexOutOfBoundsException`
- [ ] E. `body true X 0 `, then an `ArrayIndexOutOfBoundsException`

<details><summary>Show answer</summary>

A. The body ends normally. `y` is closed first and throws; with no exception pending, this one becomes the primary exception. `x` is closed next, and its exception is suppressed on the first. B closes `x` first. C is wrong: an exception from `close()` is never ignored. D and E think that only the exception of a body can carry suppressed ones.

[Read more](#suppressed-exceptions)
</details>

<br>

5. What does this code print? (Objective: Handling Exceptions)

```java
public class Q05 {
    static class Res implements AutoCloseable {
        private final String name;

        Res(String name) {
            if (name.isEmpty()) {
                throw new IllegalArgumentException("no name");
            }
            this.name = name;
            System.out.print("open-" + name + " ");
        }

        @Override
        public void close() {
            System.out.print("close-" + name + " ");
        }
    }

    public static void main(String[] args) {
        try (Res a = new Res("a"); Res b = new Res(""); Res c = new Res("c")) {
            System.out.print("body " + a + b + c);
        } catch (IllegalArgumentException problem) {
            System.out.print("catch ");
        } finally {
            System.out.println("finally");
        }
    }
}
```

- [ ] A. `open-a close-a catch finally`
- [ ] B. `open-a catch close-a finally`
- [ ] C. `open-a open-c close-c close-a catch finally`
- [ ] D. `open-a catch finally`
- [ ] E. `open-a body close-a catch finally`

<details><summary>Show answer</summary>

A. `a` is opened. The constructor for `b` throws before it prints. `c` is never opened and the body never runs. The one resource that was opened is closed, then the handler runs, then `finally`. B runs the handler before closing. C goes on opening after a failure. D forgets to close `a`. E runs the body.

[Read more](#opening-failures-and-null)
</details>

<br>

6. What is the result? (Objective: Handling Exceptions)

```java
public class Q06 {
    static class Res implements AutoCloseable {
        @Override
        public void close() {
            System.out.print("close ");
        }
    }

    static Res find(boolean present) {
        return present ? new Res() : null;
    }

    public static void main(String[] args) {
        try (Res first = find(false); Res second = find(true)) {
            System.out.print((first == null) + " " + (second == null) + " ");
        } finally {
            System.out.print("finally ");
        }
        System.out.println("end");
    }
}
```

- [ ] A. `true false close finally end`
- [ ] B. `true false `, then a `NullPointerException`
- [ ] C. `true false close close finally end`
- [ ] D. `true false finally close end`
- [ ] E. It does not compile, because a resource might be `null`.

<details><summary>Show answer</summary>

A. `first` is `null` and `second` is an object. The body prints the two comparisons. `second` is closed; for `first` there is nothing to close, and Java does not try. Then `finally`, then `end`. B expects a call to `close()` on `null`. C counts two calls. D runs `finally` before closing. E is wrong: the compiler does not care about the value.

[Read more](#opening-failures-and-null)
</details>

<br>

7. What does this code print? (Objective: Handling Exceptions)

```java
public class Q07 {
    static class Res implements AutoCloseable {
        @Override
        public void close() {
            throw new IllegalStateException("close");
        }
    }

    static String describe(RuntimeException problem) {
        return problem.getMessage() + problem.getSuppressed().length;
    }

    static String modern() {
        try (Res res = new Res()) {
            throw new IllegalArgumentException("body" + (res == null));
        } catch (RuntimeException problem) {
            return describe(problem);
        }
    }

    static String classic() {
        Res res = new Res();
        try {
            try {
                throw new IllegalArgumentException("body" + (res == null));
            } finally {
                res.close();
            }
        } catch (RuntimeException problem) {
            return describe(problem);
        }
    }

    public static void main(String[] args) {
        System.out.println(modern() + " " + classic());
    }
}
```

- [ ] A. `bodyfalse1 close0`
- [ ] B. `bodyfalse1 bodyfalse1`
- [ ] C. `close0 close0`
- [ ] D. `bodyfalse0 close0`
- [ ] E. `bodyfalse1 close1`

<details><summary>Show answer</summary>

A. In `modern`, the exception of the body stays primary and the one from `close()` is suppressed on it: message `bodyfalse`, one suppressed exception. In `classic`, the exception thrown by `res.close()` in `finally` replaces the one from the inner `try` block: message `close`, nothing suppressed, and the body's exception is lost. B gives `finally` the behaviour of try-with-resources. C does the opposite. D drops the exception from `close()`. E thinks `finally` records what it replaced.

[Read more](#suppressed-exceptions)
</details>

<br>

8. What is the result? (Objective: Handling Exceptions)

```java
public class Q08 {
    static class Ledger implements AutoCloseable {
        void post(int cents) {
            System.out.println("posted " + cents);
        }

        @Override
        public void close() throws Exception {
            System.out.println("closed");
        }
    }

    public static void main(String[] args) {
        try (Ledger ledger = new Ledger()) {
            ledger.post(500);
        } finally {
            System.out.println("finally");
        }
    }
}
```

- [ ] A. `posted 500`, `closed`, `finally`
- [ ] B. `posted 500`, `finally`, `closed`
- [ ] C. It does not compile, because `close()` may not declare `Exception`.
- [ ] D. It does not compile, because the exception that `close()` declares is neither caught nor declared.
- [ ] E. It compiles, because a `finally` block takes care of the exception.

<details><summary>Show answer</summary>

D. `Ledger.close()` declares the checked `Exception`. The statement calls `close()` implicitly, so `main` must catch `Exception` or declare it. A `finally` block catches nothing. A would be the output if `main` declared `throws Exception`. B has the order wrong as well. C is wrong: `AutoCloseable.close()` itself declares `Exception`, so the override may. E confuses `finally` with `catch`.

[Read more](#the-close-method)
</details>

<br>

9. What does this code print? (Objective: Handling Exceptions)

```java
public class Q09 {
    static int total = 0;

    static class Counter implements AutoCloseable {
        void add(int amount) {
            total += amount;
        }

        @Override
        public void close() {
            total += 10;
            System.out.print("close ");
        }
    }

    static int run() {
        try (Counter counter = new Counter()) {
            counter.add(1);
            return total;
        } finally {
            total += 100;
            System.out.print("finally ");
        }
    }

    public static void main(String[] args) {
        int returned = run();
        System.out.println(returned + " " + total);
    }
}
```

- [ ] A. `close finally 1 111`
- [ ] B. `finally close 1 111`
- [ ] C. `close finally 111 111`
- [ ] D. `close finally 11 111`
- [ ] E. `close finally 1 11`

<details><summary>Show answer</summary>

A. `counter.add(1)` makes the total 1. `return total` evaluates the value 1. Then the resource is closed, which adds 10 and prints `close`. Then `finally` adds 100 and prints `finally`. The method returns the 1 that was evaluated; the field is 111 by the time `main` prints it. B runs `finally` before closing. C and D let later changes reach a value that was already evaluated. E leaves out the `finally` block's addition.

[Read more](#closing-order)
</details>

<br>

10. What does this code print? (Objective: Handling Exceptions)

```java
public class Q10 {
    static class Door implements AutoCloseable {
        boolean open = true;

        @Override
        public void close() {
            open = false;
        }
    }

    public static void main(String[] args) {
        Door outer = new Door();
        Door seen = null;
        try (outer; Door inner = new Door()) {
            seen = inner;
            System.out.print(outer.open + " " + inner.open + " ");
            throw new IllegalStateException("stop");
        } catch (IllegalStateException problem) {
            System.out.print(outer.open + " " + seen.open + " ");
        } finally {
            outer.open = true;
        }
        System.out.println(outer.open + " " + seen.open);
    }
}
```

- [ ] A. `true true false false true false`
- [ ] B. `true true true true true false`
- [ ] C. `true true false false false false`
- [ ] D. `true true true false true false`
- [ ] E. It does not compile, because `outer` is changed in the `finally` block.

<details><summary>Show answer</summary>

A. In the body both doors are open. The body throws; `inner` is closed, then `outer`, and only then does the handler run, so it sees both closed. `seen` refers to the same object as `inner`, whose variable is out of scope by then. `finally` sets the field of `outer` back to `true`; nobody reopens the other door. B runs the handler before closing. C forgets the `finally` block. D thinks a resource that was declared earlier is not closed by the statement. E is wrong: the `finally` block changes a field of the object, not the variable `outer`, which stays effectively final.

[Read more](#a-resource-declared-earlier)
</details>

## Practice Lab

Write `ExportJob.java` in a folder of your own: one class with a `main` method and two nested static classes.

1. `ExportFailedException` is a checked exception with a constructor that takes a message.
2. `Connection` implements `AutoCloseable`. Its constructor takes a name and a flag that says whether closing fails, and prints `open <name>`. The method `write(String line)` prints `<name> < <line>`. `close()` prints `close <name>` and, if the flag is set, throws `ExportFailedException` with the message `<name> did not close`. Decide what the header of `close()` must say.
3. Write `static void export(String orderId, boolean bodyFails, boolean closeFails)`. It opens a connection named `database` and one named `file` in one header, both with the flag `closeFails`. The body writes `lock <orderId>` to the database; then, if `bodyFails` is set, it throws `ExportFailedException` with the message `cannot export <orderId>`; otherwise it writes the order id to the file. A `finally` block prints `export of <orderId> ended`. The method has no `catch` block.
4. Write `static void run(String orderId, boolean bodyFails, boolean closeFails)`. It calls `export` and prints `ok`. For an `ExportFailedException` it prints `failed: ` with the message, and for every suppressed exception a line with two spaces, `also: ` and its message.
5. In `main`, call `run` for `O-1` with no failure, `O-2` with a failing body, `O-3` with failing closes, and `O-4` with both.
6. Before you run it with `java ExportJob.java`, write down the lines you expect for `O-4`, in order. There are nine.
7. For `O-3`, which exception is the primary one, and why that one?
8. Move the `finally` block's line into a `catch (ExportFailedException problem)` block that prints it and then throws `problem` again. Does the output change?
9. Change the header so that `file` is declared first. Predict the changes in the output for `O-3`.
10. Declare `close()` with `throws Exception` and read what the compiler says about `export`.

Try it before you open the model solution in [`solution/ExportJob.java`](solution/ExportJob.java). The expected output is written in the comment at the top of that file.

## What Next

[Unit 20](../20-arrays/unit-20.md) starts the part on arrays and collections. Files and streams, the resources you will meet most often, come in Units 33 and 34.
