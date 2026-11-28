[Index](../README.md) | Previous: [17 Records, Sealed Types, and Patterns](../17-records-sealed-and-patterns/unit-17.md) | Next: [19 Try-With-Resources](../19-try-with-resources/unit-19.md)

# Exception Basics

| | |
| --- | --- |
| Exam objective | Handling Exceptions: handle exceptions using `try`/`catch`/`finally`, try-with-resources, and multi-catch blocks, including custom exceptions. Try-with-resources is the subject of Unit 19. |
| Prerequisites | [Unit 13](../13-inheritance-and-polymorphism/unit-13.md) (subclasses and overriding) and [Unit 16](../16-casting-and-instanceof/unit-16.md) (`instanceof`). |
| Study time | About 4 hours: 1.5 hours of reading, 1.5 hours for the quiz, 1 hour for the lab. |

## Goal

After this unit you can say of any exception class whether it is checked or unchecked, and of any method whether the compiler accepts the way it deals with the checked ones. You can follow a `try` statement with several `catch` blocks and a `finally` block line by line and say what is printed, what is returned and what is thrown. You can write an exception class of your own, wrap one exception in another, and throw an exception again without losing it.

## First Mental Model

A method can end in two ways. It can return, and then the caller continues with the next statement. Or it can throw, and then the caller does not continue: the exception travels up the chain of callers, method by method, until some method has a `catch` block that fits. Everything between the `throw` and that `catch` block is abandoned. If no method catches the exception, the thread ends and the JVM prints the stack trace.

An exception is an ordinary object. Its class says what kind of problem occurred, and the class is what `catch` blocks test, with the same rule as `instanceof`.

The compiler takes part for one group of exception classes, the checked ones. For these it demands that every method either catches the exception or says in its header that it may throw it. For all other exceptions it demands nothing.

## Vocabulary

| Term | Meaning |
| --- | --- |
| `Throwable` | The superclass of everything that can be thrown and caught. |
| checked exception | A subclass of `Exception` that is not a subclass of `RuntimeException`. The compiler enforces "catch or declare" for it. |
| unchecked exception | `RuntimeException`, `Error` and their subclasses. The compiler enforces nothing. |
| `throw` | The statement that throws an exception object: `throw new IOException("disk");` |
| `throws` | The part of a method header that lists the exceptions the method may throw. |
| handler | A `catch` block. |
| multi-catch | One `catch` block for several exception types, separated by `\|`. |
| `finally` | A block after `try` that runs however the `try` statement ends. |
| cause | An exception stored inside another one, to record what led to it. |
| to propagate | To leave a method through an exception that the method does not catch. |
| stack trace | The list of method calls that were active when the exception was created. |

## Run This Unit

Open a terminal in this folder. The main example submits orders. `OrderSubmissionService` fails in a different way for each scenario, three small classes are the exceptions of this shop, and `OrderExceptionApplication` shows what the caller does with each failure.

```sh
javac --release 21 -Xlint:all -Werror InventoryUnavailableException.java PaymentDeclinedException.java OrderSubmissionException.java OrderSubmissionService.java OrderExceptionApplication.java
java OrderExceptionApplication
```

Expected output:

```text
Submitted: ORD-160
Attempt complete: ORD-160
Handled InventoryUnavailableException: keyboard is unavailable
Attempt complete: ORD-161
Handled PaymentDeclinedException: card was declined
Attempt complete: ORD-162
Translated OrderSubmissionException: submission integration failed
Cause: IOException: payment gateway unavailable
Rejected argument: order id must not be blank
```

The [Worked Trace](#worked-trace) follows the nine lines.

## The Throwable Family

**Rule: an exception is checked when its class extends `Exception` without extending `RuntimeException`; `RuntimeException`, `Error` and all their subclasses are unchecked.**

```text
Throwable
├── Error                      unchecked
│   ├── StackOverflowError
│   └── OutOfMemoryError
└── Exception                  checked
    ├── IOException            checked
    │   └── FileNotFoundException
    └── RuntimeException       unchecked
        ├── ArithmeticException
        ├── ClassCastException
        ├── NullPointerException
        ├── IndexOutOfBoundsException
        │   ├── ArrayIndexOutOfBoundsException
        │   └── StringIndexOutOfBoundsException
        ├── IllegalStateException
        └── IllegalArgumentException
            └── NumberFormatException
```

The position in this tree decides everything; the name decides nothing. `RuntimeException` extends `Exception` and is still unchecked, with all its subclasses. `Exception` itself and `Throwable` itself count as checked.

`ExceptionKinds.java` asks each object for its superclass:

```java
static String kind(Throwable problem) {
    return problem instanceof RuntimeException || problem instanceof Error ? "unchecked" : "checked";
}
```

An `Error` reports that the JVM itself is in trouble. A program does not normally catch one, although the language allows it.

The unchecked exceptions that an exam question is most likely to produce:

| Exception | A line that throws it | Thrown by |
| --- | --- | --- |
| `ArrayIndexOutOfBoundsException` | `slots[2] = 1;` for an array of length 2 | the JVM |
| `NullPointerException` | `missing.length()` when `missing` is `null`; also unboxing `null` | the JVM |
| `ClassCastException` | `(Integer) text` when the object is a `String` | the JVM |
| `ArithmeticException` | `10 / zero` with `int` operands | the JVM |
| `NegativeArraySizeException` | `new int[-1]` | the JVM |
| `NumberFormatException` | `Integer.parseInt("12a")` | library code |
| `StringIndexOutOfBoundsException` | `"abc".charAt(3)` | library code |
| `IllegalArgumentException` | a method that rejects an argument | your code and library code |
| `IllegalStateException` | a method called at the wrong moment | your code and library code |
| `StackOverflowError` | recursion that never ends | the JVM |
| `ExceptionInInitializerError` | an exception in a static initialiser | the JVM |

The second half of `ExceptionKinds.java` provokes six of them in turn and catches each as a `RuntimeException`.

```sh
javac --release 21 -Xlint:all -Werror ExceptionKinds.java
java ExceptionKinds
```

Expected output:

```text
Exception: checked, extends Throwable
IOException: checked, extends Exception
FileNotFoundException: checked, extends IOException
RuntimeException: unchecked, extends Exception
IllegalArgumentException: unchecked, extends RuntimeException
NumberFormatException: unchecked, extends IllegalArgumentException
StackOverflowError: unchecked, extends VirtualMachineError
1 ArrayIndexOutOfBoundsException
2 NullPointerException
3 ClassCastException
4 ArithmeticException
5 NumberFormatException
6 StringIndexOutOfBoundsException
```

## Catch or Declare

**Rule: a method in which a checked exception can occur must either catch it or name it, or one of its superclasses, in its `throws` clause.**

`CatchOrDeclare.java` has a method that may throw a checked exception, and says so:

```java
static void load(String name) throws IOException {
    if (name.isBlank()) {
        throw new IOException("no file name");
    }
    System.out.println("loaded " + name);
}
```

Every caller of `load` now has the same two choices. `loadQuietly` catches:

```java
static void loadQuietly(String name) {
    try {
        load(name);
    } catch (IOException problem) {
        System.out.println("caught: " + problem.getMessage());
    }
}
```

`loadAll` declares, and passes the problem on to its own caller:

```java
static void loadAll() throws IOException {
    load("orders");
    load(" ");
    load("customers");
}
```

The second call throws. `loadAll` has no handler, so it ends at once, and `customers` is never loaded.

Three details of the rule:

- The compiler does not ask whether the exception will occur. It reads the `throws` clause of the method that is called. A method that declares `throws IOException` and never throws is legal, and its callers must still catch or declare.
- `main` is a method like any other. `public static void main(String[] args) throws IOException` is legal; an exception that leaves `main` ends the program with a stack trace.
- An unchecked exception needs neither. `check` in the same file throws `IllegalArgumentException` and has no `throws` clause. Naming an unchecked exception in a `throws` clause is allowed and changes nothing.

**Rule: an overriding method may declare fewer checked exceptions than the method it overrides, or narrower ones, but no new and no broader ones.**

```java
static class Reader {
    void read() throws IOException {
```

```java
static class FileReader extends Reader {
    @Override
    void read() throws FileNotFoundException {
```

```java
static class MemoryReader extends Reader {
    @Override
    void read() {
```

Both overrides are legal: `FileNotFoundException` is a subclass of `IOException`, and no exception at all is fewer. The reason for the rule is the caller. Code that holds a `Reader` variable was compiled against `Reader.read()` and handles `IOException`; an override that threw a plain `Exception` would get past that handler. The rule limits checked exceptions only. An override may add any unchecked exception.

The compiler looks at the type of the variable, as it does for every other question:

```java
MemoryReader memory = new MemoryReader();
memory.read();

Reader reader = new FileReader();
try {
    reader.read();
} catch (IOException problem) {
```

The first call needs no `try`, because `MemoryReader.read()` declares nothing. The second needs one, because `Reader.read()` declares `IOException`, whatever object the variable holds.

```sh
javac --release 21 -Xlint:all -Werror CatchOrDeclare.java
java CatchOrDeclare
```

Expected output:

```text
loaded products
caught: no file name
loaded orders
loadAll stopped: no file name
unchecked: negative quantity
MemoryReader.read
FileReader.read
```

## Catch Blocks

**Rule: when the `try` block throws, the rest of that block is skipped and the `catch` blocks are tested from top to bottom; the first one whose type fits the exception runs, and no other.**

"Fits" means what `instanceof` means: the exception's class is the type of the handler or a subclass of it. `CatchBlocks.java`:

```java
static String store(String text) {
    try {
        int value = Integer.parseInt(text.strip());
        int[] slots = new int[2];
        slots[value] = 100 / value;
        return "stored " + slots[value] + " in slot " + value;
    } catch (NumberFormatException problem) {
        return "not a number";
    } catch (ArithmeticException | ArrayIndexOutOfBoundsException problem) {
        return problem.getClass().getSimpleName();
    } catch (RuntimeException problem) {
        return "other: " + problem.getClass().getSimpleName();
    }
}
```

| Call | What is thrown, and where | Handler |
| --- | --- | --- |
| `store(" 1 ")` | nothing | none: the `try` block returns |
| `store("one")` | `NumberFormatException` in `parseInt` | the first |
| `store("0")` | `ArithmeticException` in `100 / value` | the second |
| `store("5")` | `ArrayIndexOutOfBoundsException`: 100 / 5 is computed, then the assignment to `slots[5]` fails | the second |
| `store(null)` | `NullPointerException` in `text.strip()` | the third, because the first two do not fit |

Because the first fitting handler wins, the order of the handlers matters, and the compiler checks it:

- A handler for a subclass must stand before the handler for its superclass. The other order is a compile error, since the second handler could never run.
- A handler for a checked exception that the `try` block cannot throw is a compile error. `Exception` and `Throwable` are excepted from this, because they also cover the unchecked exceptions, which any code may throw. A handler for an unchecked exception is always allowed.

A multi-catch handler has three rules of its own:

- The types are separated by `|`, and there is one variable name, at the end.
- The types may not be related as subclass and superclass. `FileNotFoundException | IOException` is rejected; `IOException` alone already covers both.
- The variable is implicitly final. In a handler with a single type it is an ordinary variable and may be assigned.

After a handler has run, the program continues after the whole `try` statement. It never goes back into the `try` block. The end of `CatchBlocks.java` shows this: `before`, `caught`, `after`, and the line after the failing cast is lost.

A variable that is declared inside the `try` block exists only there. Neither a handler nor the `finally` block can use it.

```sh
javac --release 21 -Xlint:all -Werror CatchBlocks.java
java CatchBlocks
```

Expected output:

```text
stored 100 in slot 1
not a number
ArithmeticException
ArrayIndexOutOfBoundsException
other: NullPointerException
before
caught
after
```

## The finally Block

**Rule: a `finally` block runs when its `try` statement is left, in whichever way: normally, through `return`, `break` or `continue`, through an exception that was caught, or through one that was not.**

A `try` block needs at least one `catch` block or a `finally` block. `finally` comes last, and there is at most one. `FinallyFlow.java`:

```java
static void run(String text) {
    try {
        System.out.print("try ");
        Integer.parseInt(text);
        System.out.print("parsed ");
    } catch (NumberFormatException problem) {
        System.out.print("catch ");
    } finally {
        System.out.print("finally ");
    }
    System.out.println("end");
}
```

`run("42")` prints `try parsed finally end`, and `run("x")` prints `try catch finally end`. If the exception were of a type that no handler fits, the method would print `try finally` and then pass the exception on, without reaching `end`.

The only way around `finally` is to stop the JVM, for example with `System.exit(0)` inside the `try` block.

**Rule: a `return` statement evaluates its value first; then `finally` runs; then the method returns the value that was evaluated.**

```java
static int savedValue() {
    int number = 1;
    try {
        return number;
    } finally {
        number = 2;
        System.out.print("finally sets " + number + ", method returns ");
    }
}
```

The method returns 1. The value was copied when `return number` was evaluated, and the later assignment changes only the variable. If the value is a reference, the copy is of the reference: a `finally` block that changes the object behind it changes what the caller sees. Question 4 of the quiz uses that.

**Rule: when a `finally` block itself ends with `return` or with an exception, that replaces whatever the `try` statement was about to do.**

```java
static int replacedValue() {
    try {
        return 1;
    } finally {
        return 2;
    }
}
```

This returns 2. The same construction makes an exception disappear: `swallowed()` in the file throws `IllegalStateException` in its `try` block, returns 3 in `finally`, and the caller gets 3 and never hears of the exception. And an exception thrown in `finally` replaces the one from the `try` block:

```java
try {
    throw new IllegalStateException("from try");
} finally {
    throw new IllegalArgumentException("from finally");
}
```

The caller receives `from finally`; the first exception is lost. The compiler warns about all three methods with `finally clause cannot complete normally`, and the file needs `@SuppressWarnings("finally")` to pass `-Werror`. On the exam there is no warning to help; you have to see it.

```sh
javac --release 21 -Xlint:all -Werror FinallyFlow.java
java FinallyFlow
```

Expected output:

```text
try parsed finally end
try catch finally end
finally sets 2, method returns 1
2
3
from finally
```

## Throwing, Wrapping and Rethrowing

**Rule: an exception class of your own is checked or unchecked by its superclass alone: extend `Exception` for a checked one, `RuntimeException` for an unchecked one.**

`ThrowingAndWrapping.java` declares one of each:

```java
static class OutOfStockException extends Exception {
    private static final long serialVersionUID = 1L;
    private final int missing;

    OutOfStockException(String product, int missing) {
        super(product + " is short by " + missing);
        this.missing = missing;
    }
```

```java
static class OrderRejectedException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    OrderRejectedException(String message, Throwable cause) {
        super(message, cause);
    }
}
```

An exception class is a normal class: it can have fields, constructors and methods. The message is handed to the superclass constructor and read back with `getMessage()`. Constructors are not inherited (Unit 13), so a class that wants the usual four forms, `()`, `(String)`, `(String, Throwable)` and `(Throwable)`, writes them itself. `serialVersionUID` is there because `Throwable` is serialisable and the compiler warns without it; Unit 35 explains it.

`throw` needs an object, and normally you create one on the spot:

```java
throw new OutOfStockException(product, wanted - inStock);
```

`throw` ends the block as `return` does. A statement directly after it is unreachable, which is a compile error.

**Rule: to turn one exception into another, pass the first as the cause, so that it is not lost.**

```java
static void order(String product, int wanted) {
    try {
        reserve(product, wanted, 3);
    } catch (OutOfStockException problem) {
        throw new OrderRejectedException("order rejected", problem);
    }
}
```

`order` has no `throws` clause, because what leaves it is unchecked. The caller can still find the original with `getCause()`. An exception thrown inside a `catch` block is not caught by the neighbouring `catch` blocks of the same `try` statement: those guard only the `try` block.

**Rule: when a handler throws its own parameter again and has not assigned to it, the compiler knows that only the exceptions of the `try` block can come out.**

```java
static void send(boolean online) throws IOException {
    try {
        if (!online) {
            throw new IOException("offline");
        }
        System.out.println("sent");
    } catch (Exception problem) {
        System.out.println("logging: " + problem.getMessage());
        throw problem;
    }
}
```

The variable has the type `Exception`, yet `throws IOException` is enough: the `try` block can throw no other checked exception.

Three methods of `Throwable` appear in questions: `getMessage()` gives the message or `null`, `getCause()` gives the cause or `null`, and `toString()`, which string concatenation uses, gives the full class name, then a colon and the message.

```sh
javac --release 21 -Xlint:all -Werror ThrowingAndWrapping.java
java ThrowingAndWrapping
```

Expected output:

```text
reserved 2 keyboard
mouse is short by 2 (2)
order rejected, cause: monitor is short by 1
sent
logging: offline
caller got IOException
null / null / java.io.IOException: disk
```

## Exam Traps

Each trap is a file in [`traps/`](traps) that you can run with `java traps/Trap01.java`. The corrected version is next to it, as `Trap01Fixed.java`.

**Trap 1: the handler for the superclass stands first.**

```java
} catch (IOException problem) {
    System.out.println("input or output failed");
} catch (FileNotFoundException problem) {
```

```text
error: exception FileNotFoundException has already been caught
```

Fix: the subclass first.

**Trap 2: a handler for a checked exception that cannot occur.**

```java
try {
    System.out.println("no file is touched here");
} catch (IOException problem) {
```

```text
error: exception IOException is never thrown in body of corresponding try statement
```

Fix: remove the handler. With `Exception` in place of `IOException` it compiles, because `Exception` covers the unchecked exceptions too.

**Trap 3: related types in a multi-catch.**

```java
} catch (FileNotFoundException | IOException problem) {
```

```text
error: Alternatives in a multi-catch statement cannot be related by subclassing
```

Fix: `catch (IOException problem)`.

**Trap 4: a checked exception that is neither caught nor declared.**

```java
public static void main(String[] args) {
    save("order");
}
```

```text
error: unreported exception IOException; must be caught or declared to be thrown
```

`save` declares `throws IOException`. That this call would not throw does not count. Fix: `throws IOException` on `main`, or a `try` statement.

**Trap 5: an override that adds a checked exception.**

```java
static class FileExporter extends Exporter {
    @Override
    void export() throws IOException {
```

```text
error: export() in FileExporter cannot override export() in Exporter
  overridden method does not throw IOException
```

Fix: throw an unchecked exception that carries the `IOException` as its cause; the JDK has `UncheckedIOException` for that.

**Trap 6: `return` in `finally`.**

```java
try {
    return 1;
} finally {
    return 2;
}
```

Compiles and returns 2. Fix: no `return` in `finally`.

**Trap 7: assigning to the variable of a multi-catch.**

```java
} catch (NumberFormatException | ArithmeticException problem) {
    problem = new IllegalStateException("replaced");
```

```text
error: multi-catch parameter problem may not be assigned
```

Fix: a new variable.

**Trap 8: a variable of the `try` block used in `finally`.**

```java
try {
    int quantity = Integer.parseInt("12");
} catch (NumberFormatException problem) {
    System.out.println("not a number");
} finally {
    System.out.println(quantity);
}
```

```text
error: cannot find symbol
  symbol:   variable quantity
```

Fix: declare the variable before `try`, and give it a value there, or the compiler will say that it might not have been initialised.

**Trap 9: an exception in `finally` hides the real one.**

```java
try {
    throw new IllegalArgumentException("order is invalid");
} finally {
    close();
}
```

`close()` throws `IllegalStateException`, and that is what the caller gets; `order is invalid` is never seen. Fix: catch the failure of `close()` inside the `finally` block. Unit 19 shows the construct that solves this properly.

## Worked Trace

`OrderSubmissionService.java` has two methods. `submit` declares three checked exceptions and throws a different one for each scenario:

```java
public String submit(String orderId, String scenario)
        throws InventoryUnavailableException, PaymentDeclinedException, IOException {
    if (orderId == null || orderId.isBlank()) {
        throw new IllegalArgumentException("order id must not be blank");
    }

    return switch (scenario) {
        case "inventory" -> throw new InventoryUnavailableException("keyboard is unavailable");
        case "payment" -> throw new PaymentDeclinedException("card was declined");
        case "gateway" -> throw new IOException("payment gateway unavailable");
        default -> "Submitted: " + orderId;
    };
}
```

`submitWithTranslation` calls `submit` and turns the `IOException` into an exception of the shop, with the original as its cause:

```java
try {
    return submit(orderId, scenario);
} catch (IOException exception) {
    throw new OrderSubmissionException("submission integration failed", exception);
}
```

`main` makes five calls. The first three go through `runDirect`, which has a multi-catch for the two business failures, a handler for `IOException`, and a `finally` block that prints `Attempt complete`.

| Call | What `submit` does | Handler that runs | Printed |
| --- | --- | --- | --- |
| `ORD-160`, `success` | returns the text | none | `Submitted: ORD-160`, then the `finally` line |
| `ORD-161`, `inventory` | throws `InventoryUnavailableException` | the multi-catch in `runDirect` | `Handled InventoryUnavailableException: keyboard is unavailable`, then the `finally` line |
| `ORD-162`, `payment` | throws `PaymentDeclinedException` | the same multi-catch | `Handled PaymentDeclinedException: card was declined`, then the `finally` line |
| `ORD-163`, `gateway`, through `submitWithTranslation` | throws `IOException` | first the handler in `submitWithTranslation`, which throws `OrderSubmissionException`; then the handler for that type in `runTranslated` | `Translated OrderSubmissionException: submission integration failed`, then `Cause: IOException: payment gateway unavailable` |
| a blank id, through `submitWithTranslation` | throws `IllegalArgumentException` before it looks at the scenario | not the `IOException` handler in `submitWithTranslation`, which does not fit; the first handler in `main` | `Rejected argument: order id must not be blank` |

Two things to notice. In the fourth call, `runTranslated` has no `finally` block, so no `Attempt complete` line follows. In the fifth call, the unchecked exception passes through `submitWithTranslation` untouched, although that method has a `try` statement: a handler that does not fit is as good as no handler.

The handlers in `main` for the three checked exceptions are there only because the compiler demands them: `submitWithTranslation` declares those exceptions, so the caller must catch or declare, even for an argument that can never get that far.

## Quiz

Every question has a file in [`quiz/`](quiz). Decide on your answer first, then run the file, for example `java quiz/Q01.java`.

1. What does this code print? (Objective: Handling Exceptions)

```java
public class Q01 {
    static void parse(String text) {
        try {
            System.out.print("A");
            Integer.parseInt(text);
            System.out.print("B");
        } catch (NumberFormatException problem) {
            System.out.print("C");
        } finally {
            System.out.print("D");
        }
        System.out.print("E");
    }

    public static void main(String[] args) {
        parse("7");
        System.out.print(" ");
        parse("seven");
        System.out.println();
    }
}
```

- [ ] A. `ABDE ACDE`
- [ ] B. `ABE ACDE`
- [ ] C. `ABDE ACD`
- [ ] D. `ABDE ABCDE`
- [ ] E. `ABDE ACE`

<details><summary>Show answer</summary>

A. With `"7"` nothing is thrown: `A`, `B`, then `finally` prints `D`, then the statement after the `try` statement prints `E`. With `"seven"`, `parseInt` throws before `B`; the handler prints `C`, `finally` prints `D`, and since the exception was caught the method continues with `E`. B runs `finally` only after an exception. C stops the method after a caught exception. D goes on in the `try` block after the failure. E leaves `finally` out after a handler.

[Read more](#the-finally-block)
</details>

<br>

2. What does this code print? (Objective: Handling Exceptions)

```java
public class Q02 {
    static String check(Object value) {
        try {
            String text = (String) value;
            return "" + 10 / text.length();
        } catch (ArithmeticException | ClassCastException problem) {
            return "first";
        } catch (IllegalArgumentException problem) {
            return "second";
        } catch (RuntimeException problem) {
            return "third";
        } catch (Exception problem) {
            return "fourth";
        }
    }

    public static void main(String[] args) {
        System.out.println(check("ab") + " " + check("") + " " + check(5) + " " + check(null));
    }
}
```

- [ ] A. `5 first first third`
- [ ] B. `5 first first fourth`
- [ ] C. `5 first third third`
- [ ] D. `5 second first third`
- [ ] E. It does not compile, because the handler for `RuntimeException` stands after handlers for its subclasses.

<details><summary>Show answer</summary>

A. `"ab"` has length 2, and 10 / 2 is 5. `""` has length 0: `ArithmeticException`, the first handler. `5` is an `Integer`, so the cast throws `ClassCastException`: again the first handler. A cast of `null` succeeds; `text.length()` then throws `NullPointerException`, which fits neither of the first two handlers but is a `RuntimeException`. B forgets that the third handler stands before the fourth and fits. C expects the cast of `5` to succeed. D takes `ArithmeticException` for a kind of `IllegalArgumentException`. E has the rule the wrong way round: subclasses first is the required order.

[Read more](#catch-blocks)
</details>

<br>

3. Choose three. Which methods do not compile? (Objective: Handling Exceptions)

```java
import java.io.FileNotFoundException;
import java.io.IOException;

public class Q03 {
    static void read() throws IOException {
        System.out.println("read");
    }

    static void one() {
        try {
            read();
        } catch (IOException problem) {
            System.out.println("one");
        } catch (FileNotFoundException problem) {
            System.out.println("missing");
        }
    }

    static void two() {
        try {
            System.out.println("two");
        } catch (FileNotFoundException problem) {
            System.out.println("missing");
        }
    }

    static void three() {
        try {
            System.out.println("three");
        } catch (Exception problem) {
            System.out.println("anything");
        }
    }

    static void four() {
        try {
            read();
        } catch (RuntimeException problem) {
            System.out.println("four");
        }
    }

    static void five() {
        try {
            System.out.println("five");
        } catch (IllegalStateException problem) {
            System.out.println("state");
        }
    }

    public static void main(String[] args) {
        one();
        two();
        three();
        four();
        five();
    }
}
```

- [ ] A. `one`
- [ ] B. `two`
- [ ] C. `three`
- [ ] D. `four`
- [ ] E. `five`

<details><summary>Show answer</summary>

A, B and D. In `one`, the handler for `IOException` already catches every `FileNotFoundException`. In `two`, the `try` block cannot throw the checked `FileNotFoundException`. In `four`, `read()` declares `IOException`, and a handler for `RuntimeException` does not catch it, so it is neither caught nor declared. `three` compiles: a handler for `Exception` is always allowed. `five` compiles: a handler for an unchecked exception is always allowed.

[Read more](#catch-blocks)
</details>

<br>

4. What does this code print? (Objective: Handling Exceptions)

```java
public class Q04 {
    static int counter = 0;

    static int first() {
        int local = 10;
        try {
            return local;
        } finally {
            local = 20;
            counter++;
        }
    }

    static int[] second() {
        int[] box = {10};
        try {
            return box;
        } finally {
            box[0] = 20;
            counter++;
        }
    }

    public static void main(String[] args) {
        System.out.println(first() + " " + second()[0] + " " + counter);
    }
}
```

- [ ] A. `10 10 2`
- [ ] B. `10 20 2`
- [ ] C. `20 20 2`
- [ ] D. `10 20 0`
- [ ] E. `10 10 0`

<details><summary>Show answer</summary>

B. In `first`, the value 10 is evaluated for the `return` before `finally` assigns 20 to the variable, so 10 is returned. In `second`, what is evaluated is the reference to the array; `finally` then changes the array itself, and the caller reads 20 from it. Both `finally` blocks run, so the counter is 2. A treats the array like the `int`. C lets the assignment change a value that was already evaluated. D and E think `finally` is skipped after `return`.

[Read more](#the-finally-block)
</details>

<br>

5. What is the result? (Objective: Handling Exceptions)

```java
public class Q05 {
    static void step() {
        try {
            System.out.println("try");
            throw new IllegalArgumentException("A");
        } catch (IllegalArgumentException problem) {
            System.out.println("catch");
            throw new IllegalStateException("B");
        } finally {
            System.out.println("finally");
            throw new UnsupportedOperationException("C");
        }
    }

    public static void main(String[] args) {
        step();
        System.out.println("done");
    }
}
```

- [ ] A. `try`, `catch`, `finally`, then an `IllegalStateException` with the message `B`
- [ ] B. `try`, `catch`, `finally`, then an `UnsupportedOperationException` with the message `C`
- [ ] C. `try`, `catch`, then an `IllegalStateException` with the message `B`
- [ ] D. `try`, `catch`, `finally`, `done`
- [ ] E. `try`, `finally`, then an `IllegalArgumentException` with the message `A`

<details><summary>Show answer</summary>

B. The `try` block throws `A`, and the handler catches it and throws `B`. Before `B` can leave the method, `finally` runs, and it throws `C`, which replaces `B`. Only `C` reaches `main`, which does not catch it, so `done` is not printed. A forgets that an exception from `finally` replaces the pending one. C skips `finally`. D thinks one of the exceptions was handled for good. E skips the handler.

[Read more](#the-finally-block)
</details>

<br>

6. Choose two. Which classes do not compile? (Objective: Handling Exceptions)

```java
import java.io.FileNotFoundException;
import java.io.IOException;

public class Q06 {
    static class Source {
        void open() throws IOException {
        }

        void close() {
        }
    }

    static class First extends Source {
        @Override
        void open() {
        }
    }

    static class Second extends Source {
        @Override
        void open() throws FileNotFoundException {
        }
    }

    static class Third extends Source {
        @Override
        void open() throws Exception {
        }
    }

    static class Fourth extends Source {
        @Override
        void close() throws IllegalStateException {
        }
    }

    static class Fifth extends Source {
        @Override
        void close() throws IOException {
        }
    }

    public static void main(String[] args) {
        System.out.println("compiled");
    }
}
```

- [ ] A. `First`
- [ ] B. `Second`
- [ ] C. `Third`
- [ ] D. `Fourth`
- [ ] E. `Fifth`

<details><summary>Show answer</summary>

C and E. `Third` declares `Exception`, which is broader than the `IOException` of `Source.open()`. `Fifth` adds a checked exception to `close()`, which declares none. `First` declares fewer exceptions, which is allowed. `Second` declares a subclass of `IOException`, which is allowed. `Fourth` adds an unchecked exception, and the rule does not limit those.

[Read more](#catch-or-declare)
</details>

<br>

7. What does this code print? (Objective: Handling Exceptions)

```java
public class Q07 {
    static class StockException extends Exception {
        StockException(String message) {
            super(message);
        }
    }

    static class OrderException extends RuntimeException {
        OrderException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    static void reserve(int quantity) throws StockException {
        if (quantity > 3) {
            throw new StockException("only 3 left");
        }
    }

    static void order(int quantity) {
        try {
            reserve(quantity);
            System.out.print("reserved ");
        } catch (StockException problem) {
            throw new OrderException("rejected", problem);
        }
    }

    public static void main(String[] args) {
        try {
            order(2);
            order(5);
            order(1);
        } catch (OrderException problem) {
            System.out.println(problem.getMessage() + " / " + problem.getCause().getMessage()
                    + " / " + (problem.getCause() instanceof RuntimeException));
        }
    }
}
```

- [ ] A. `reserved rejected / only 3 left / false`
- [ ] B. `reserved rejected / only 3 left / true`
- [ ] C. `reserved rejected / rejected / false`
- [ ] D. `reserved reserved rejected / only 3 left / false`
- [ ] E. It does not compile, because `order` throws an exception without a `throws` clause.

<details><summary>Show answer</summary>

A. `order(2)` prints `reserved `. `order(5)` fails in `reserve`; the handler wraps the `StockException` in an `OrderException` and throws that. It leaves `order` and the `try` block in `main`, so `order(1)` never runs. `getMessage()` is the message of the outer exception, `getCause()` is the `StockException`, which extends `Exception` and is not a `RuntimeException`. B takes the cause for unchecked. C mixes up the two messages. D goes on in the `try` block after the exception. E is wrong because `OrderException` is unchecked.

[Read more](#throwing-wrapping-and-rethrowing)
</details>

<br>

8. What is the result? (Objective: Handling Exceptions)

```java
public class Q08 {
    static void inner() {
        try {
            System.out.println("inner try");
            Object text = "kb";
            Integer number = (Integer) text;
            System.out.println("inner end " + number);
        } catch (ArithmeticException problem) {
            System.out.println("inner catch");
        } finally {
            System.out.println("inner finally");
        }
        System.out.println("inner after");
    }

    static void outer() {
        try {
            inner();
            System.out.println("outer end");
        } finally {
            System.out.println("outer finally");
        }
    }

    public static void main(String[] args) {
        outer();
        System.out.println("main end");
    }
}
```

- [ ] A. `inner try`, `inner finally`, `outer finally`, then a `ClassCastException`
- [ ] B. `inner try`, `inner catch`, `inner finally`, `inner after`, `outer end`, `outer finally`, `main end`
- [ ] C. `inner try`, `inner finally`, `inner after`, `outer finally`, then a `ClassCastException`
- [ ] D. `inner try`, then a `ClassCastException`
- [ ] E. `inner try`, `inner finally`, `outer finally`, `main end`

<details><summary>Show answer</summary>

A. The cast throws `ClassCastException`. The handler in `inner` is for `ArithmeticException` and does not fit, so `inner` runs its `finally` block and passes the exception on; `inner after` is skipped. `outer` has no handler at all; it runs its `finally` block and passes the exception on. `main` does not catch it. B takes the handler to fit. C continues in `inner` after an uncaught exception. D leaves out the `finally` blocks. E thinks that `finally` handles the exception.

[Read more](#the-finally-block)
</details>

<br>

9. What is the result? (Objective: Handling Exceptions)

```java
import java.io.IOException;

public class Q09 {
    static void send(String text) throws IOException {
        try {
            if (text.isEmpty()) {
                throw new IOException("empty");
            }
            System.out.println("sent " + text);
        } catch (Exception problem) {
            System.out.println("log " + problem.getMessage());
            throw problem;
        }
    }

    public static void main(String[] args) {
        try {
            send("a");
            send("");
            send("c");
        } catch (IOException problem) {
            System.out.println("main " + problem.getMessage());
        }
    }
}
```

- [ ] A. `sent a`, `log empty`, `main empty`
- [ ] B. `sent a`, `log empty`, `main empty`, `sent c`
- [ ] C. `sent a`, `log empty`, `sent c`
- [ ] D. It does not compile: `throw problem` throws an `Exception`, and `send` declares only `IOException`.
- [ ] E. It does not compile: `main` must catch `Exception`.

<details><summary>Show answer</summary>

A. The handler in `send` throws its parameter again without having assigned to it, and the `try` block can throw only `IOException` as a checked exception, so the compiler accepts `throws IOException`. The second call logs and throws; `main` catches, and the third call never runs. B and C continue after the exception. D and E judge by the declared type of the variable, which the compiler does not do here.

[Read more](#throwing-wrapping-and-rethrowing)
</details>

<br>

10. What does this code print? (Objective: Handling Exceptions)

```java
public class Q10 {
    public static void main(String[] args) {
        int[] stock = null;
        String code = "KB";
        int zero = 0;
        for (int attempt = 1; attempt <= 4; attempt++) {
            try {
                switch (attempt) {
                    case 1 -> System.out.println(stock[10 / zero]);
                    case 2 -> System.out.println(code.charAt(2));
                    case 3 -> System.out.println(Integer.parseInt(code.substring(2)));
                    default -> System.out.println(new int[zero - 1].length);
                }
            } catch (RuntimeException problem) {
                System.out.println(problem.getClass().getSimpleName());
            }
        }
    }
}
```

- [ ] A. `NullPointerException`, `StringIndexOutOfBoundsException`, `NumberFormatException`, `NegativeArraySizeException`
- [ ] B. `ArithmeticException`, `StringIndexOutOfBoundsException`, `NumberFormatException`, `NegativeArraySizeException`
- [ ] C. `ArithmeticException`, `ArrayIndexOutOfBoundsException`, `NumberFormatException`, `NegativeArraySizeException`
- [ ] D. `ArithmeticException`, `StringIndexOutOfBoundsException`, `StringIndexOutOfBoundsException`, `NegativeArraySizeException`
- [ ] E. `ArithmeticException`, `StringIndexOutOfBoundsException`, `NumberFormatException`, `ArrayIndexOutOfBoundsException`

<details><summary>Show answer</summary>

B. In `stock[10 / zero]` the index is evaluated before the array is accessed, so the division fails first and the `null` is never reached. `"KB".charAt(2)` is one past the end of a string. `code.substring(2)` is legal, since the start index may equal the length; it gives the empty string, which `parseInt` rejects. `new int[-1]` throws `NegativeArraySizeException`. A accesses the array before computing the index. C uses the array exception for a string. D lets `substring(2)` fail. E confuses creating an array with indexing one.

[Read more](#the-throwable-family)
</details>

## Practice Lab

Write `OrderIntake.java` in a folder of your own: one class with a `main` method and two nested static exception classes.

1. `OutOfStockException` is checked. Its constructor takes a product name and the number of missing items, and builds the message `<product> is short by <missing>`. A method `missing()` gives the number back.
2. `InvalidOrderException` is unchecked. Its constructor takes a message and a cause.
3. Write `static int parseQuantity(String text)`. It strips the text and parses it. A `NumberFormatException` is turned into an `InvalidOrderException` with the message `quantity is not a number` and the original as its cause. A quantity of zero or less is an `InvalidOrderException` with the message `quantity must be positive: <quantity>` and no cause.
4. Write `static void reserve(String product, int quantity, int inStock)`, which throws `OutOfStockException` when the quantity is larger than the stock. Decide what its header must say.
5. Write `static String accept(String product, String quantityText)`. It parses the quantity and reserves it against a stock of 5. It returns `accepted <quantity> <product>`; for an `OutOfStockException`, `waiting list: ` with the message and, in parentheses, the missing number; for an `InvalidOrderException`, `invalid: ` with the message and, if there is a cause, `, cause ` and the simple class name of the cause. In every case it prints `checked <product>` before it returns.
6. In `main`, print the result of `accept` for `keyboard` with `" 2 "`, `mouse` with `"8"`, `monitor` with `"two"` and `cable` with `"0"`.
7. Write down the eight lines you expect, in their order, before you run it with `java OrderIntake.java`. Pay attention to which line of each pair comes first.
8. Add a call for `dock` with `null`. Predict what `accept` does, then run it. Wrap this one call in a `try` statement in `main` that prints `not handled by accept: ` and the simple class name.
9. Swap the two handlers in `accept`. Does it still compile? Then replace the first with a handler for `Exception` and read the compiler's message.
10. Remove the `throws` clause from `reserve` and read the two messages the compiler gives.

Try it before you open the model solution in [`solution/OrderIntake.java`](solution/OrderIntake.java). The expected output is written in the comment at the top of that file.

## What Next

[Unit 19](../19-try-with-resources/unit-19.md) is about the statement that closes files and connections by itself, and about what happens when closing fails as well.
