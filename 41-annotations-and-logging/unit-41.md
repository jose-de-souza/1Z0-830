[Index](../README.md) | Previous: [40 JARs, Dependency Analysis, and Runtime Images](../40-jars-and-runtime-images/unit-40.md) | Next: [42 Exam Simulation](../42-exam-simulation/unit-42.md)

# Annotations and Java Logging

| | |
| --- | --- |
| Exam objective | Oracle's topic list ends with two things that candidates are expected to know besides the numbered objectives: to use the annotations `@Override`, `@FunctionalInterface`, `@Deprecated`, `@SuppressWarnings` and `@SafeVarargs`, and to understand the basics of the Java Logging API. Writing annotation processors is not an exam topic; one section at the end describes it. |
| Prerequisites | [Unit 13](../13-inheritance-and-polymorphism/unit-13.md) (overriding), [Unit 25](../25-deques-and-wildcard-generics/unit-25.md) (generics, raw types, unchecked warnings) and [Unit 26](../26-functional-interfaces-and-lambdas/unit-26.md) (functional interfaces, `Supplier`). |
| Study time | About 5 hours: 2 hours of reading, 1.5 hours for the quiz, 1.5 hours for the lab. |

## Goal

After this unit you can say for each of the five standard annotations what it makes the compiler do, where it may be written, and which compile error it leads to when misused. You can read any use of an annotation, with its elements, defaults and shorthand forms, and tell a legal use from an illegal one. For a piece of logging code you can say which records are printed: you know the seven levels in order, the two places where a level is checked, how a logger gets its level from its parent, and when a message is built and when not.

The unit has two halves that can be studied on different days: annotations first, then logging.

## First Mental Model

**Annotations.** An annotation is a note attached to a piece of a program: a class, a method, a field, a parameter. It starts with `@`. It is not a statement and it does nothing. It is information, and somebody else reads it and acts:

- the compiler, for the five annotations of this unit: it checks more, or warns less;
- a tool that runs during compilation, such as a code generator;
- a framework that inspects the classes while the program runs.

So the question to ask about an annotation is never "what does it do" but "who reads it, and what does that reader do".

**Logging.** `System.out.println` writes a line, always, to one place. A logger separates three decisions that `println` mixes:

- **How important is this message?** The code that writes it says so, with a level: `SEVERE`, `INFO`, `FINE`.
- **Which messages are wanted today?** A setting, changed without touching the code: only warnings in production, everything while hunting an error.
- **Where do they go?** To the console, a file, a network address. That is the work of handlers.

A message that is not wanted costs almost nothing, which is why logging statements stay in the code for good.

## Vocabulary

| Term | Meaning |
| --- | --- |
| annotation | A note of the form `@Name` or `@Name(...)` attached to a declaration. |
| element | A named value of an annotation, as `since` in `@Deprecated(since = "9")`. |
| marker annotation | An annotation used without elements, as `@Override`. |
| meta-annotation | An annotation on the declaration of an annotation, as `@Target`. |
| retention | How long an annotation is kept: in the source only, in the class file, or until run time. |
| heap pollution | A variable of a generic type that refers to an object of another type, as a `List<String>` variable pointing at a list of integers. |
| logger | The object that code hands its messages to; it has a name. |
| level | The importance of a message, and the threshold of a logger or handler. |
| log record | One message on its way: level, text, parameters, time, the exception if any. |
| handler | The object that writes records somewhere. |
| formatter | The object that turns a record into text for a handler. |
| root logger | The logger with the empty name, parent of all others. |

## Run This Unit

Open a terminal in this folder. The main example is a checkout that logs what it does and carries annotations of its own, which are read twice: by an annotation processor while the code is compiled, and by reflection while it runs. The processor must be compiled first, since the second compilation runs it.

```sh
mkdir build/processor build/classes build/generated
javac --release 21 -Xlint:all -Werror -d build/processor BusinessRuleProcessor.java
javac --release 21 -Xlint:all -Werror -cp build/processor -processorpath build/processor -processor BusinessRuleProcessor -s build/generated -d build/classes @application-sources.txt
java -cp build/classes CheckoutDiagnosticsApplication
```

Expected output:

```text
Failure propagated: negative checkout total
Annotations: component=checkout inherited=true
Rules: non-negative-total/INFO, audited-checkout/WARNING
Processing: generated=[CheckoutProcessor#process:non-negative-total:INFO, CheckoutProcessor#process:audited-checkout:WARNING] runtime=[CheckoutProcessor#process:non-negative-total:INFO, CheckoutProcessor#process:audited-checkout:WARNING] equal=true
Result: CheckoutResult[orderId=O-1301, totalCents=3000]
Logs: [INFO|Processing order O-1301, INFO|Completed order O-1301 total 3000, INFO|Processing order O-1302, WARNING|Checkout failed for O-1302|IllegalStateException]
```

`@application-sources.txt` hands `javac` a file with the names of the source files, one in each line. In PowerShell, write `mkdir build/processor, build/classes, build/generated`. The second `javac` command also prints two notes that the processor writes. The last line of the output is the exam's part of this example; the [Worked Trace](#worked-trace) explains it. The smaller examples of the unit are single files in this folder.

## @Override

**Rule: `@Override` on a method makes it a compile error if the method does not override or implement a method of a supertype; it changes nothing else.**

The annotation is a request to the compiler: "I mean this to be an override. Tell me if it is not." Without it, a method that misses the inherited one by a parameter type is silently a new method, an overload.

```java
static class Loose {
    // An overload: Object.equals takes an Object. No @Override, so nothing warns.
    public boolean equals(Loose other) {
        return other != null && code.equals(other.code);
    }
}

static class Strict {
    @Override
    public boolean equals(Object other) {
        return other instanceof Strict strict && code.equals(strict.code);
    }
```

`List.contains` calls `equals(Object)`. `Loose` has not overridden that, so the list compares by identity.

```sh
javac --release 21 -Xlint:all -Werror OverrideRule.java
java OverrideRule
```

Expected output:

```text
true
false
true
Strict KB
```

Where `@Override` is legal and where not:

| On | Result |
| --- | --- |
| a method that overrides a superclass method | fine |
| a method that implements an interface method | fine |
| a method that redeclares a public method of `Object` in an interface | fine |
| a method with the same name and other parameter types | error: it is an overload |
| a method with the name of a private superclass method | error: private methods are not inherited |
| a static method with the signature of a static superclass method | error: static methods are hidden, not overridden |
| a field, a constructor, a class | error: the annotation is for methods only |

The annotation is never required. Leaving it out of a correct override changes nothing.

## @FunctionalInterface

**Rule: `@FunctionalInterface` makes it a compile error if the interface does not have exactly one abstract method; default methods, static methods and the public methods of `Object` do not count.**

```java
@FunctionalInterface
interface Discount {
    int apply(int cents);

    default Discount then(Discount next) {
        return cents -> next.apply(apply(cents));
    }

    static Discount none() {
        return cents -> cents;
    }

    // Declared by Object too, so it does not count as a second abstract method.
    @Override
    String toString();
}
```

Like `@Override`, it only checks. An interface with one abstract method can be the target of a lambda with or without it:

```java
// Comparator carries the annotation; Comparable is functional without it.
System.out.println(Comparator.class.isAnnotationPresent(FunctionalInterface.class) + " "
        + Comparable.class.isAnnotationPresent(FunctionalInterface.class));
Comparable<String> byLength = other -> 3 - other.length();
```

```sh
javac --release 21 -Xlint:all -Werror FunctionalRule.java
java FunctionalRule
```

Expected output:

```text
1700
2000
true
true false
1
```

Counting the abstract methods:

| Interface | Abstract methods that count | Functional |
| --- | --- | --- |
| one abstract method | 1 | yes |
| one abstract method, three default methods | 1 | yes |
| one abstract method and `boolean equals(Object)` | 1 | yes |
| no abstract method, one default method | 0 | no |
| two abstract methods | 2 | no |
| extends a functional interface and adds an abstract method | 2 | no |
| extends a functional interface and adds nothing, or redeclares the same method | 1 | yes |

The annotation is for interfaces only. On a class, an enum or an annotation it is an error.

## @Deprecated

**Rule: `@Deprecated` marks something that should no longer be used; the compiler warns where other code uses it, with a `deprecation` warning, or with a `removal` warning if `forRemoval = true`.**

```java
class Prices {
    /**
     * @deprecated use {@link #gross(int, int)}, which takes the tax rate.
     */
    @Deprecated(since = "2.0")
    static int gross(int cents) {
        return gross(cents, 20);
    }

    /**
     * @deprecated rounding was wrong; will be removed.
     */
    @Deprecated(since = "1.5", forRemoval = true)
    static int oldGross(int cents) {
        return cents * 12 / 10;
    }
```

The annotation has two elements, both optional:

| Element | Type | Default | Meaning |
| --- | --- | --- | --- |
| `since` | `String` | `""` | the version in which it was deprecated |
| `forRemoval` | `boolean` | `false` | `true`: it will be deleted in a later version |

What the compiler prints for a call from another class:

```text
warning: [removal] oldGross(int) in Prices has been deprecated and marked for removal
Note: DeprecatedRule.java uses or overrides a deprecated API.
Note: Recompile with -Xlint:deprecation for details.
```

The two kinds are treated differently. A use of something marked for removal gets a full warning by default. An ordinary deprecated use gets only the note at the end, unless `-Xlint:deprecation` or `-Xlint:all` asks for details. Each kind has its own name for `@SuppressWarnings`:

```java
@SuppressWarnings("deprecation")
static int callDeprecated() {
    return Prices.gross(1000);
}

@SuppressWarnings("removal")
static int callForRemoval() {
    return Prices.oldGross(1000);
}
```

`"deprecation"` does not silence a removal warning.

More to know:

- A deprecated method works exactly as before. The annotation changes no behaviour.
- There is no warning for a use inside the same top-level class as the declaration. That is why `Prices` is a class of its own in the example.
- The Javadoc tag `@deprecated`, with a small d, is the place for the explanation and the replacement. The annotation is what the compiler reads. Use both.
- `@Deprecated` can stand on nearly every declaration: classes, methods, constructors, fields, parameters, modules.
- It is kept until run time, so reflection can read it, as the last lines of the example do.

```sh
javac --release 21 -Xlint:all -Werror DeprecatedRule.java
java DeprecatedRule
```

Expected output:

```text
1200 1200 1070
since 2.0, forRemoval false
since 1.5, forRemoval true
false
```

## @SuppressWarnings

**Rule: `@SuppressWarnings` tells the compiler not to report the named kinds of warnings inside the annotated declaration; it never suppresses an error, and it does not change what the code does.**

Its one element is `String[] value()`: one name, or several in braces.

```java
@SuppressWarnings({"rawtypes", "unchecked"})
static void fill(List codes) {
    codes.add("KB-21");
    codes.add("MS-10");
}
```

The names that matter:

| Name | Silences |
| --- | --- |
| `"unchecked"` | operations whose generic type safety the compiler cannot check |
| `"rawtypes"` | the use of a generic type without type arguments |
| `"deprecation"` | uses of deprecated code |
| `"removal"` | uses of code deprecated for removal |
| `"serial"`, `"fallthrough"`, `"varargs"`, `"try"` | the lint categories of those names |

A name that the compiler does not know is ignored, without an error.

Put the annotation on the smallest declaration that contains the warning: a local variable before a method, a method before a class.

```java
// The annotation on a local variable covers this one statement only.
@SuppressWarnings("unchecked")
List<String> codes = legacyCodes();
```

It can stand on a class, a method, a constructor, a field, a parameter, a local variable declaration and a module. It cannot stand on a statement that is not a declaration, such as an assignment or a method call.

The example ends with what the silenced warning was about:

```java
@SuppressWarnings("unchecked")
List<Integer> numbers = legacyCodes();
System.out.println(numbers.size());
try {
    Integer first = numbers.get(0);
```

The list holds strings. The assignment compiles and runs, the size is 2, and the first read as an `Integer` throws `ClassCastException`. Suppressing a warning is a statement by the programmer that the code is right all the same. Here the statement is false.

```sh
javac --release 21 -Xlint:all -Werror SuppressRule.java
java SuppressRule
```

Expected output:

```text
[KB-21, MS-10]
2
ClassCastException
```

## @SafeVarargs

**Rule: `@SafeVarargs` is the author's promise that a method does nothing unsafe with its varargs parameter of a generic type; it removes the unchecked warnings at the declaration and at every call, and it is allowed only on methods that cannot be overridden: constructors, static methods, final methods and private methods.**

For `T... items` or `List<String>... lists` the compiler must create an array of a generic type, and such arrays cannot be checked at run time (Unit 25). So it warns twice: "possible heap pollution" at the method, and "unchecked generic array creation" at each call. If the method only reads the array, nothing can go wrong, and the author says so:

```java
// Safe: the method only reads the array that the compiler made for the arguments.
@SafeVarargs
static <T> List<T> listOf(T... items) {
```

The four places where it may stand, all in the example:

```java
@SafeVarargs
Basket(T... first) {

@SafeVarargs
final void addAll(T... more) {

@SafeVarargs
private int countOf(T... wanted) {
```

| On | Result |
| --- | --- |
| a static varargs method | fine |
| a constructor with varargs | fine |
| a final instance method with varargs | fine |
| a private instance method with varargs | fine, since Java 9 |
| an instance method that can be overridden | error: neither final nor private |
| an abstract method, a method of an interface that is not static or private | error |
| a method without varargs | error: not a varargs method |

The reason for the restriction: the promise is about one method body. An overriding method would have another body, and the promise would not cover it.

The compiler does not check the promise. The last method of the example breaks it:

```java
// Not safe, and the annotation is a lie: the method writes into the array.
@SafeVarargs
@SuppressWarnings("varargs")
static String firstOfFirst(List<String>... lists) {
    Object[] array = lists;
    array[0] = List.of(42);
    return lists[0].get(0);
}
```

An array of lists is an `Object[]` too, and at run time a list of integers is as good a `List` as any. The store succeeds. The `ClassCastException` comes one line later, where a `String` is expected.

Compared with `@SuppressWarnings("unchecked")` on the method: that would silence the warning at the declaration only, and every caller would still be warned. `@SafeVarargs` settles it for the callers too.

```sh
javac --release 21 -Xlint:all -Werror SafeVarargsRule.java
java SafeVarargsRule
```

Expected output:

```text
[[KB-21], [MS-10, HD-5]]
1
ClassCastException
```

The five annotations together:

| Annotation | Stands on | Elements | Effect in the compiler |
| --- | --- | --- | --- |
| `@Override` | methods | none | error if nothing is overridden |
| `@FunctionalInterface` | interfaces | none | error unless exactly one abstract method |
| `@Deprecated` | nearly all declarations | `since`, `forRemoval` | warnings where it is used |
| `@SuppressWarnings` | declarations | `value`: the warning names | fewer warnings |
| `@SafeVarargs` | constructors; static, final, private methods | none | no unchecked warnings for the varargs parameter |

## Annotation Use Syntax

**Rule: an annotation is written as `@Name`, as `@Name(value)` if its only element given is named `value`, or as `@Name(element = value, ...)`; every element without a default must be given, and values must be constants.**

The five standard annotations already show the three forms: `@Override`, `@SuppressWarnings("unchecked")`, `@Deprecated(since = "9", forRemoval = true)`. To read annotated code with confidence, it helps to see where the elements come from. An annotation is declared with `@interface`, and its elements look like methods without parameters:

```java
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE, ElementType.METHOD})
@interface Audit {
    String value();

    int level() default 1;

    String[] tags() default {};

    Risk risk() default Risk.LOW;
}
```

Uses of it:

```java
@Audit("orders")
static class Orders {
    @Audit(value = "cancel", level = 3, tags = {"money", "mail"}, risk = Risk.HIGH)
    void cancel() {
    }

    @Slow
    @Audit(value = "export", tags = "files")
    void export() {
    }
```

The rules, each of which is a source of exam questions:

| Rule | Legal | Not legal |
| --- | --- | --- |
| An element without a default must be given. | `@Audit("a")` | `@Audit(level = 2)` |
| The name `value` may be left out only if it is the one element given. | `@Audit("a")` | `@Audit("a", level = 2)` |
| With several elements, each is written as `name = value`, in any order. | `@Audit(level = 2, value = "a")` | |
| An array element takes braces; for one value they may be left out. | `tags = {"x", "y"}`, `tags = "x"`, `tags = {}` | `tags = "x", "y"` |
| A value is a constant expression, an enum constant, a class literal or another annotation. | `level = 1 + 1` | `level = compute()` |
| `null` is never a value. | | `value = null` |
| An annotation without elements, or with defaults for all, needs no parentheses. | `@Slow`, `@Slow()` | |

An element can have one of these types and no other: a primitive type, `String`, `Class`, an enum, another annotation, or a one-dimensional array of one of these. `Integer`, `Object` or `List<String>` are not allowed.

```sh
javac --release 21 -Xlint:all -Werror AnnotationSyntax.java
java AnnotationSyntax
```

Expected output:

```text
orders level=1 tags=[] risk=LOW
cancel level=3 tags=[money, mail] risk=HIGH
export level=1 tags=[files] risk=LOW
true false null
```

The program reads the annotations by reflection: `getAnnotation` returns an object whose methods are the elements, or `null` if the annotation is not there.

## Annotations on Annotations

**Rule: `@Target` says where an annotation may be written, and `@Retention` says how long it is kept; without `@Retention(RetentionPolicy.RUNTIME)` an annotation cannot be seen by reflection.**

The declaration of `Audit` above carries two annotations itself. There are five such meta-annotations in `java.lang.annotation`:

| Meta-annotation | Says | If absent |
| --- | --- | --- |
| `@Target({ElementType.TYPE, ...})` | on which kinds of declaration the annotation may stand | on every kind of declaration |
| `@Retention(RetentionPolicy.X)` | `SOURCE`: dropped by the compiler. `CLASS`: in the class file, not at run time. `RUNTIME`: readable by reflection. | `CLASS` |
| `@Inherited` | a subclass counts as annotated if its superclass is; for annotations on classes only | not inherited |
| `@Repeatable(Container.class)` | the annotation may stand more than once on one declaration | once only |
| `@Documented` | Javadoc shows the annotation | not shown |

Common values of `ElementType`: `TYPE` (class, interface, enum, record), `FIELD`, `METHOD`, `PARAMETER`, `CONSTRUCTOR`, `LOCAL_VARIABLE`, `ANNOTATION_TYPE`, `PACKAGE`, `MODULE`, `TYPE_USE`.

How the five standard annotations are declared explains what was said about them:

| Annotation | Target | Retention |
| --- | --- | --- |
| `@Override` | `METHOD` | `SOURCE` |
| `@SuppressWarnings` | types, fields, methods, parameters, constructors, local variables, modules | `SOURCE` |
| `@FunctionalInterface` | `TYPE` | `RUNTIME` |
| `@Deprecated` | nearly everything | `RUNTIME` |
| `@SafeVarargs` | `CONSTRUCTOR`, `METHOD` | `RUNTIME` |

The example `MetaAnnotations` declares three annotations that differ only in retention, an inherited one and a repeatable one:

```java
@Draft
@Reviewed
@Released
@Component("base")
static class Base {
}

@Role("admin")
@Role("auditor")
static class Child extends Base {
}
```

```sh
javac --release 21 -Xlint:all -Werror MetaAnnotations.java
java MetaAnnotations
```

Expected output:

```text
false false true
base false
role admin
role auditor
false true
```

- First line: of `@Draft` (`SOURCE`), `@Reviewed` (no `@Retention`, so `CLASS`) and `@Released` (`RUNTIME`), only the last is visible to the running program.
- Second line: `Child` has `@Component` through `@Inherited`, and does not have `@Released`, which is not inherited.
- Last line: two `@Role` annotations are stored as one `@Roles` container that holds both. Asking for `Role` directly finds nothing; `getAnnotationsByType` looks into the container.

## Loggers and Levels

**Rule: a record is written only if its level is at least the level of the logger, and then only by handlers whose own level it also reaches; the levels from high to low are `SEVERE`, `WARNING`, `INFO`, `CONFIG`, `FINE`, `FINER`, `FINEST`.**

The API is in the package `java.util.logging` and in the module `java.logging`. A logger is obtained by name, and has one method for each level:

```java
Logger logger = Logger.getLogger("shop.orders");

logger.severe("disk full");
logger.warning("disk almost full");
logger.info("order shipped");
logger.config("region is EU");
logger.fine("3 lines in order");
logger.finer("entering total()");
logger.finest("line 1 is KB-21");
```

| Level | Number | Meant for |
| --- | --- | --- |
| `SEVERE` | 1000 | failures |
| `WARNING` | 900 | possible problems |
| `INFO` | 800 | messages for the operator |
| `CONFIG` | 700 | settings in effect |
| `FINE` | 500 | tracing for developers |
| `FINER` | 400 | more detail |
| `FINEST` | 300 | most detail |

Two more constants serve as thresholds only: `Level.OFF`, above all, lets nothing pass; `Level.ALL`, below all, lets everything pass. There are no levels named `ERROR`, `DEBUG` or `TRACE`; those belong to other logging libraries.

A level set on a logger is a threshold: `setLevel(Level.FINE)` lets `FINE` and everything above it through. A record that passes goes to the logger's handlers, and each handler has a threshold of its own.

Without any setup, logging works like this: the root logger has the level `INFO` and one `ConsoleHandler`, which also has the level `INFO` and writes to `System.err`, with date, time, class and method in front. A new logger has no level of its own and takes the root's. So out of the box, `info` and above appear, and `config` and below do not.

The examples of this unit must print the same text on every run. So each of them cuts its logger off from the root's handler with `setUseParentHandlers(false)` and adds a small handler of its own that prints level and message to `System.out`:

```java
static class Printer extends Handler {
    @Override
    public void publish(LogRecord record) {
        if (isLoggable(record)) {
            System.out.println(name + " " + record.getLevel() + ": " + record.getMessage());
        }
    }
```

A handler made this way has the level `ALL`. The example then logs the seven messages four times, with different thresholds:

```sh
javac --release 21 -Xlint:all -Werror LogLevels.java
java LogLevels
```

Expected output:

```text
-- logger level not set, handler ALL
out SEVERE: disk full
out WARNING: disk almost full
out INFO: order shipped
-- logger FINE, handler ALL
out SEVERE: disk full
out WARNING: disk almost full
out INFO: order shipped
out CONFIG: region is EU
out FINE: 3 lines in order
-- logger FINE, handler WARNING
out SEVERE: disk full
out WARNING: disk almost full
-- logger OFF
1000 900 800 700 500 400 300
```

- First block: the logger has no level, so the root's `INFO` applies.
- Second block: the logger's own `FINE`.
- Third block: the logger passes five records on, and the handler writes two.
- Fourth block: nothing.

Both thresholds must be low enough. Lowering the logger's level alone shows nothing new on the default console, whose handler stays at `INFO`.

## Messages, Parameters and Suppliers

**Rule: `log(Level, String, ...)` takes the level as an argument and can carry parameters for `{0}`, `{1}` or an exception; a message given as a `Supplier<String>` is built only if the record passes the logger's level.**

The general method is `log`. The methods named after levels are short forms of it.

| Call | Use |
| --- | --- |
| `logger.info("text")`, `logger.log(Level.INFO, "text")` | a fixed text |
| `logger.log(Level.INFO, "order {0} shipped", "O-17")` | one parameter |
| `logger.log(Level.INFO, "order {0} has {1} lines", new Object[] {"O-17", 3})` | several parameters, as an array |
| `logger.log(Level.WARNING, "payment failed", exception)` | a message and the exception that caused it |
| `logger.fine(() -> "text " + costly())`, `logger.log(Level.FINE, () -> ...)` | a message that is built on demand |
| `logger.isLoggable(Level.FINE)` | asks whether a record of that level would pass |

The placeholders are numbered from zero, in braces. They are not `%s`, and the methods are not `printf`: `logger.info("order %s", id)` does not compile, since `info` takes one argument. The parameters are put into the text by the formatter, at the end of the record's way, and not by the logger.

The exception in the fourth form travels inside the record. Handlers print its stack trace. Never write `logger.warning("failed: " + exception)` when the exception itself can be passed on.

The example shows the cost of an unwanted message:

```java
// FINE is below the logger's level. The text is built all the same, and then thrown away.
logger.fine("eager: " + report());
// A supplier is asked only if the record will be logged.
logger.fine(() -> "lazy: " + report());
logger.info(() -> "lazy: " + report());
System.out.println("report() ran " + reports + " times");
```

Java evaluates the arguments of a call before the call. In the first line `report()` runs, the strings are joined, and then `fine` finds that nobody wants the result. The lambda in the second line is only an object; its body never runs. The third is wanted, and runs.

```sh
javac --release 21 -Xlint:all -Werror LogMessages.java
java LogMessages
```

Expected output:

```text
INFO: plain message
INFO: order O-17 shipped
INFO: order O-17 has 3 lines
WARNING: payment failed [java.lang.IllegalStateException: card declined]
INFO: lazy: report 2
report() ran 2 times
false true true
```

## Logger Names and Parents

**Rule: logger names form a tree by their dots; a logger without a level of its own uses the level of the nearest ancestor that has one, and a record that a logger accepts is handed to its own handlers and to the handlers of all its ancestors.**

`Logger.getLogger("shop.orders")` returns the same object every time it is called with that name. By convention the name is the name of the class or package that logs. The parent of `shop.orders.mail` is `shop.orders`, if such a logger exists, or else the next existing one upwards; the root logger, with the name `""`, is on top.

```java
shop.setLevel(Level.WARNING);
System.out.println(mail.getLevel() + " " + mail.isLoggable(Level.INFO) + " " + mail.isLoggable(Level.WARNING));

mail.info("not logged");
mail.warning("mail server slow");

orders.setLevel(Level.FINE);
mail.fine("now logged");
shop.fine("still not logged");
```

```sh
javac --release 21 -Xlint:all -Werror LogHierarchy.java
java LogHierarchy
```

Expected output:

```text
true
shop.orders shop []
null false true
orders handler got WARNING from shop.orders.mail: mail server slow
shop handler got WARNING from shop.orders.mail: mail server slow
orders handler got FINE from shop.orders.mail: now logged
shop handler got FINE from shop.orders.mail: now logged
```

- `mail.getLevel()` is `null`: nothing was set on it. Its effective level is `WARNING`, from `shop`, two steps up.
- The warning from `mail` reaches the handler of `orders` and then the handler of `shop`. `mail` itself has no handler.
- After `orders.setLevel(Level.FINE)`, the nearest ancestor of `mail` with a level is `orders`. The `FINE` record passes, and it reaches the handler of `shop` as well, although the level of `shop` is `WARNING`. The level check happens once, at the logger that is called. On the way up, only the handlers' own levels count.
- `shop.fine` is checked against the level of `shop` and dropped.

`setUseParentHandlers(false)` on a logger stops the way up at that logger. The example sets it on `shop`, so that nothing reaches the root's console handler.

The way of a record, in one list:

1. The logger that is called compares the record's level with its effective level. Too low: the end. A supplier is not even asked.
2. The logger hands the record to each of its own handlers.
3. Each handler compares the level with its own, and if it passes, formats and writes the record.
4. If the logger uses parent handlers, which is the default, the same happens with the handlers of its parent, and so on up to the root.

## Handlers and Formatters

**Rule: a handler decides where records go and has a level and a formatter of its own; the JDK's `ConsoleHandler` writes to `System.err`.**

| Handler | Writes to | Default level | Default formatter |
| --- | --- | --- | --- |
| `ConsoleHandler` | `System.err` | `INFO` | `SimpleFormatter` |
| `FileHandler` | a file, or a set of rotating files | `ALL` | `XMLFormatter` |
| `StreamHandler` | any `OutputStream` | `INFO` | `SimpleFormatter` |

| Formatter | Produces |
| --- | --- |
| `SimpleFormatter` | one or two lines of text: date, time, source, level, message, stack trace |
| `XMLFormatter` | an XML element for each record |

The methods that connect the parts: `logger.addHandler(handler)`, `handler.setLevel(level)`, `handler.setFormatter(formatter)`, `logger.setUseParentHandlers(false)`.

In a real program these settings are usually not made in code. They come from a properties file, named with `-Djava.util.logging.config.file=...`, with lines such as `.level = INFO` and `shop.orders.level = FINE`. That is the second of the three decisions from the start of this unit: which messages are wanted is settled outside the program.

## Beyond the Exam: Who Else Reads Annotations

The main example has annotations of its own, `@BusinessRule` and `@StoreComponent`, and shows the two other kinds of reader. The exam asks about neither.

**At compile time: an annotation processor.** `BusinessRuleProcessor` is a class that the compiler loads and calls while it compiles the application. That is why the processor is compiled first, and why the second `javac` command names it with `-processor` and `-processorpath`. The compiler hands it every method that carries `@BusinessRule`. The processor does two things. It checks: a rule on a private method is reported as an error, and the compilation fails. And it generates: it writes a new source file, `GeneratedBusinessRuleIndex.java`, into `build/generated`, with the list of all rules it has seen; the compiler compiles that file together with the rest. Libraries that write code for you, for mapping records to JSON or for dependency injection, work this way. The annotation needs no more than `SOURCE` retention for it.

**At run time: reflection.** `RuntimeBusinessRuleRegistry` finds the same rules while the program runs, with `getAnnotationsByType`, as the examples of this unit did. That needs `RUNTIME` retention, and costs time at every start, but no extra step in the build.

The `Processing:` line of the output prints both lists and shows that they are equal.

## Exam Traps

Each trap is a file in [`traps/`](traps) that states at its top what must happen; the corrected version is next to it. Run one with `java traps/Trap01.java`.

**Trap 1: `@Override` on an overload.**

```java
@Override
public boolean equals(Item other) {
```

```text
error: method does not override or implement a method from a supertype
```

Here the annotation does its work: without it, the mistake would compile. Fix: the parameter type `Object`.

**Trap 2: `@FunctionalInterface` with two abstract methods.**

```java
@FunctionalInterface
interface Rule {
    boolean test(int cents);

    String name();
}
```

```text
error: Unexpected @FunctionalInterface annotation
  Rule is not a functional interface
    multiple non-overriding abstract methods found in interface Rule
```

Fix: make one of them a default method.

**Trap 3: `@SafeVarargs` on a method that can be overridden.**

```java
@SafeVarargs
<T> String join(T... items) {
```

```text
error: Invalid SafeVarargs annotation. Instance method <T>join(T...) is neither final nor private.
```

Fix: `final`, `private` or `static`.

**Trap 4: `@SafeVarargs` without varargs.**

```java
@SafeVarargs
static <T> T first(List<T> items) {
```

```text
error: Invalid SafeVarargs annotation. Method <T>first(List<T>) is not a varargs method.
```

A generic parameter is not enough. Fix: remove the annotation, or take `T...`.

**Trap 5: leaving out an element that has no default.**

```java
@Audit(level = 2)
```

```text
error: annotation @Audit is missing a default value for the element 'value'
```

Fix: `@Audit(value = "orders", level = 2)`.

**Trap 6: the `value` shorthand together with another element.**

```java
@Audit("orders", level = 2)
```

```text
error: annotation values must be of the form 'name=value'
```

Fix: write `value = "orders"`.

**Trap 7: an annotation where its `@Target` does not allow it.**

```java
@Target(ElementType.METHOD)
@interface Audit {
```

```java
@Audit("orders")
static class Orders {
```

```text
error: annotation interface not applicable to this kind of declaration
```

Fix: add `ElementType.TYPE` to the target, or annotate a method.

**Trap 8: lowering the handler's level only.**

```java
printer.setLevel(Level.FINE);
logger.addHandler(printer);
logger.fine("stock of KB-21 is 4");
```

Compiles and prints nothing. The logger has no level of its own, the root's `INFO` applies, and the record never reaches the handler. Fix: `logger.setLevel(Level.FINE)` as well. The opposite mistake, lowering the logger and not the handler, fails the same way on the default console.

**Trap 9: building a message that nobody wants.**

```java
logger.fine("stock: " + countStock());
```

`countStock()` runs although `FINE` is not logged. Fix: `logger.fine(() -> "stock: " + countStock());`.

## Worked Trace

The last line of the main example's output, and how it comes about. `main` configures the logger:

```java
Logger logger = Logger.getLogger("store.checkout");
logger.setUseParentHandlers(false);
logger.setLevel(Level.ALL);
var handler = new CollectingLogHandler();
handler.setLevel(Level.INFO);
handler.setFormatter(new DeterministicLogFormatter());
logger.addHandler(handler);
```

The logger lets everything pass; the handler takes `INFO` and above, formats each record as level, a bar and the message, and keeps the texts in a list. Then two orders are processed by this method:

```java
logger.log(Level.INFO, "Processing order {0}", request.orderId());
logger.fine(() -> "Rule count " + rules.size());
...
    logger.log(Level.INFO, "Completed order {0} total {1}",
            new Object[] {request.orderId(), Integer.toString(total)});
...
} catch (RuntimeException exception) {
    logger.log(Level.WARNING, "Checkout failed for " + request.orderId(), exception);
    throw exception;
}
```

| Call | Logger, level `ALL` | Handler, level `INFO` | In the list |
| --- | --- | --- | --- |
| `log(INFO, "Processing order {0}", "O-1301")` | passes | passes | `INFO\|Processing order O-1301` |
| `fine(() -> "Rule count ...")` | passes; the supplier runs | dropped | nothing |
| `log(INFO, "Completed order {0} total {1}", ...)` | passes | passes | `INFO\|Completed order O-1301 total 3000` |
| `log(INFO, "Processing order {0}", "O-1302")` | passes | passes | `INFO\|Processing order O-1302` |
| `fine(...)` | passes; the supplier runs | dropped | nothing |
| `log(WARNING, "Checkout failed for O-1302", exception)` | passes | passes | `WARNING\|Checkout failed for O-1302\|IllegalStateException` |

Two details. The supplier of the `fine` call does run, because the logger's level is `ALL`; the record is dropped one step later, by the handler. A supplier saves work only when the logger's own level stops the record. And the total is passed as `Integer.toString(total)` and not as a number: a number in a `{1}` placeholder is formatted for the default locale, and 3000 would come out as `3,000` or `3.000`.

The other lines:

| Line | Why |
| --- | --- |
| `Failure propagated: negative checkout total` | The second order's rule returns -1; the method logs the exception and throws it again. |
| `Annotations: component=checkout inherited=true` | `@StoreComponent` stands on the superclass and is declared `@Inherited`. |
| `Rules: non-negative-total/INFO, audited-checkout/WARNING` | The method carries `@BusinessRule` twice; the annotation is `@Repeatable`. The first use relies on the default of `severity`. |
| `Processing: ... equal=true` | The list written by the processor at compile time and the list found by reflection at run time. |
| `Result: CheckoutResult[orderId=O-1301, totalCents=3000]` | 2500 plus the shipping rule's 500. |

## Quiz

Every question has a file in [`quiz/`](quiz) that states the result at its top. Decide on your answer before you run it. The class `Printer` in questions 7 and 8 is a handler that prints the message of each record it accepts, followed by a space.

1. What does this code print? (Objective: `@Override`)

```java
import java.util.ArrayList;
import java.util.List;

public class Q01 {
    static class Sku {
        final String code;

        Sku(String code) {
            this.code = code;
        }

        public boolean equals(Sku other) {
            return other != null && code.equals(other.code);
        }

        public int hashCode() {
            return code.hashCode();
        }
    }

    public static void main(String[] args) {
        Sku first = new Sku("KB");
        Sku second = new Sku("KB");
        Object third = second;
        List<Sku> list = new ArrayList<>(List.of(first));
        list.remove(second);
        System.out.println(first.equals(second) + " " + first.equals(third) + " " + list.contains(second) + " "
                + list.size());
    }
}
```

- [ ] A. `true true true 0`
- [ ] B. `true false false 1`
- [ ] C. `true false true 0`
- [ ] D. `false false false 1`
- [ ] E. It does not compile, because `equals` lacks `@Override`.

<details><summary>Show answer</summary>

B. `equals(Sku)` is an overload, not an override. `first.equals(second)` has a `Sku` argument and calls it: `true`. `first.equals(third)` has an argument of static type `Object` and calls the inherited `Object.equals`: `false`. `List.remove` and `contains` call `equals(Object)` too, so nothing is removed and nothing found. A treats the method as an override. C lets the list find the overload. D forgets that the overload is chosen for a `Sku` argument. E is wrong: `@Override` is never required. With it, the compiler would have reported the mistake.

[Read more](#override)
</details>

<br>

2. Which `@Override` makes this code fail to compile? (Objective: `@Override`)

```java
public class Q02 {
    interface Shape {
        double area();

        static String unit() {
            return "cm2";
        }
    }

    static class Base {
        static String kind() {
            return "base";
        }

        private int sides() {
            return 0;
        }

        protected Object copy() {
            return new Base();
        }
    }

    static class Square extends Base implements Shape {
        @Override
        public double area() {
            return 4.0;
        }

        @Override
        public Square copy() {
            return new Square();
        }

        @Override
        public String toString() {
            return "square";
        }

        @Override
        int sides() {
            return 4;
        }
    }

    public static void main(String[] args) {
        System.out.println(new Square().copy() + " " + new Square().area());
    }
}
```

- [ ] A. The one on `area()`
- [ ] B. The one on `copy()`
- [ ] C. The one on `toString()`
- [ ] D. The one on `sides()`
- [ ] E. None; the code compiles and prints `square 4.0`.

<details><summary>Show answer</summary>

D. `Base.sides()` is private. It is not inherited, so the method in `Square` is a new method and overrides nothing. A is fine: implementing an interface method counts. B is fine: an override may return a subtype, here `Square` for `Object`. C overrides the method of `Object`. E would be right without the fourth annotation.

[Read more](#override)
</details>

<br>

3. Choose two. Which of these interfaces do not compile? (Objective: `@FunctionalInterface`)

```java
import java.util.function.Supplier;

public class Q03 {
    @FunctionalInterface
    interface Priced {
        int cents();

        boolean equals(Object other);
    }

    @FunctionalInterface
    interface Named extends Priced {
        String name();
    }

    @FunctionalInterface
    interface Marker {
        default int cents() {
            return 0;
        }
    }

    @FunctionalInterface
    interface Source<T> extends Supplier<T> {
        static <T> Source<T> of(T value) {
            return () -> value;
        }
    }

    @FunctionalInterface
    interface Offer extends Priced {
        @Override
        int cents();

        default String label() {
            return cents() + " cents";
        }
    }

    public static void main(String[] args) {
        Offer offer = () -> 500;
        System.out.println(offer.label() + " " + Source.of("KB").get());
    }
}
```

- [ ] A. `Priced`
- [ ] B. `Named`
- [ ] C. `Marker`
- [ ] D. `Source`
- [ ] E. `Offer`

<details><summary>Show answer</summary>

B and C. `Named` inherits `cents()` and adds `name()`: two abstract methods. `Marker` has a default method and no abstract one. A is fine: `equals(Object)` is a public method of `Object` and does not count. D inherits its one abstract method, `get()`, from `Supplier`, and adds a static method. E redeclares the inherited `cents()`, which is still one method, and adds a default method.

[Read more](#functionalinterface)
</details>

<br>

4. What does this code print? (Objective: `@Deprecated`)

```java
public class Q04 {
    static class Rates {
        @Deprecated
        static int vat() {
            return 19;
        }

        @Deprecated(since = "9", forRemoval = true)
        static int oldVat() {
            return 16;
        }

        static int reduced() {
            return 7;
        }
    }

    public static void main(String[] args) throws NoSuchMethodException {
        Deprecated plain = Rates.class.getDeclaredMethod("vat").getAnnotation(Deprecated.class);
        Deprecated removal = Rates.class.getDeclaredMethod("oldVat").getAnnotation(Deprecated.class);
        Deprecated none = Rates.class.getDeclaredMethod("reduced").getAnnotation(Deprecated.class);
        System.out.println("[" + plain.since() + "] " + plain.forRemoval() + " [" + removal.since() + "] "
                + removal.forRemoval() + " " + (none != null));
    }
}
```

- [ ] A. `[] false [9] true false`
- [ ] B. `[null] false [9] true false`
- [ ] C. `[] true [9] true false`
- [ ] D. `[] false [9] true true`
- [ ] E. A `NullPointerException` is thrown, because `@Deprecated` is not kept until run time.

<details><summary>Show answer</summary>

A. The defaults of the two elements are the empty string and `false`. The second use sets both. The third method has no annotation, so `getAnnotation` returns `null`. B thinks an element can be `null`; it never is. C makes removal the default. D finds an annotation that is not there. E is wrong: `@Deprecated` has `RUNTIME` retention.

[Read more](#deprecated)
</details>

<br>

5. Choose two. Which uses of `@SafeVarargs` do not compile? (Objective: `@SafeVarargs`)

```java
import java.util.List;

public class Q05 {
    static class Tools {
        @SafeVarargs
        static <T> int a(T... items) {
            return items.length;
        }

        @SafeVarargs
        final <T> int b(T... items) {
            return items.length;
        }

        @SafeVarargs
        <T> int c(T... items) {
            return items.length;
        }

        @SafeVarargs
        private <T> int d(T... items) {
            return items.length;
        }

        @SafeVarargs
        static <T> int e(List<T> items) {
            return items.size();
        }

        @SafeVarargs
        Tools(List<String>... lists) {
            System.out.println(lists.length + d("x"));
        }
    }

    public static void main(String[] args) {
        System.out.println(Tools.a(1, 2) + new Tools(List.of("KB")).b("x"));
    }
}
```

- [ ] A. The one on `a`
- [ ] B. The one on `b`
- [ ] C. The one on `c`
- [ ] D. The one on `d`
- [ ] E. The one on `e`
- [ ] F. The one on the constructor

<details><summary>Show answer</summary>

C and E. `c` is an instance method that is neither final nor private, so a subclass could override it. `e` has no varargs parameter. A is static, B is final, D is private, and F is a constructor: none of them can be overridden, and all have a varargs parameter.

[Read more](#safevarargs)
</details>

<br>

6. Choose three. Which classes carry an annotation that does not compile? (Objective: annotation use)

```java
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

public class Q06 {
    @Retention(RetentionPolicy.RUNTIME)
    @interface Audit {
        String value();

        int level() default 1;

        String[] tags() default {};
    }

    @Audit("a")
    static class One {
    }

    @Audit(value = "b", level = 2)
    static class Two {
    }

    @Audit("c", level = 2)
    static class Three {
    }

    @Audit(level = 2)
    static class Four {
    }

    @Audit(value = "e", tags = "x")
    static class Five {
    }

    @Audit(value = "f", level = "2")
    static class Six {
    }

    public static void main(String[] args) {
        System.out.println(One.class.getAnnotation(Audit.class).value());
    }
}
```

- [ ] A. `One`
- [ ] B. `Two`
- [ ] C. `Three`
- [ ] D. `Four`
- [ ] E. `Five`
- [ ] F. `Six`

<details><summary>Show answer</summary>

C, D and F. `Three` uses the shorthand for `value` next to a named element. `Four` leaves out `value`, which has no default. `Six` gives a `String` for an `int` element. A uses the shorthand correctly, B names both elements, and E gives one string for an array element, which is allowed without braces.

[Read more](#annotation-use-syntax)
</details>

<br>

7. What does this code print? (Objective: Java Logging API)

```java
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

public class Q07 {
    static class Printer extends Handler {
        @Override
        public void publish(LogRecord record) {
            if (isLoggable(record)) {
                System.out.print(record.getMessage() + " ");
            }
        }

        @Override
        public void flush() {
        }

        @Override
        public void close() {
        }
    }

    public static void main(String[] args) {
        Logger logger = Logger.getLogger("quiz.seven");
        logger.setUseParentHandlers(false);
        Handler printer = new Printer();
        logger.addHandler(printer);

        logger.setLevel(Level.FINE);
        printer.setLevel(Level.INFO);
        logger.severe("A");
        logger.info("B");
        logger.config("C");
        logger.fine("D");

        logger.setLevel(Level.WARNING);
        printer.setLevel(Level.ALL);
        logger.warning("E");
        logger.info("F");
        logger.finest("G");
        System.out.println("end");
    }
}
```

- [ ] A. `A B C D E end`
- [ ] B. `A B E end`
- [ ] C. `A B E F G end`
- [ ] D. `A E end`
- [ ] E. `A B C D E F G end`

<details><summary>Show answer</summary>

B. In the first part the logger passes `FINE` and above, but the handler takes `INFO` and above: `A` and `B`. In the second part the handler takes everything, but the logger passes `WARNING` and above: `E` only. A ignores the handler's level in the first part. C ignores the logger's level in the second. D places `INFO` below the handler's threshold. E ignores all levels.

[Read more](#loggers-and-levels)
</details>

<br>

8. What does this code print? (Objective: Java Logging API)

```java
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

public class Q08 {
    static class Printer extends Handler {
        @Override
        public void publish(LogRecord record) {
            if (isLoggable(record)) {
                System.out.print(record.getMessage() + " ");
            }
        }

        @Override
        public void flush() {
        }

        @Override
        public void close() {
        }
    }

    public static void main(String[] args) {
        Logger parent = Logger.getLogger("quiz.eight");
        Logger child = Logger.getLogger("quiz.eight.child");
        parent.setUseParentHandlers(false);
        parent.setLevel(Level.WARNING);
        parent.addHandler(new Printer());
        child.addHandler(new Printer());

        System.out.print(child.getLevel() + " " + (child.getParent() == parent) + " ");
        child.info("A");
        child.warning("B");
        child.setLevel(Level.INFO);
        child.info("C");
        parent.info("D");
        System.out.println("end");
    }
}
```

- [ ] A. `null true B B C C end`
- [ ] B. `null true B C end`
- [ ] C. `WARNING true B B C end`
- [ ] D. `null true A A B B C C D end`
- [ ] E. `null true B B C C D end`

<details><summary>Show answer</summary>

A. The child has no level of its own: `getLevel()` is `null`, and its effective level is the parent's `WARNING`. So `A` is dropped and `B` passes, and `B` goes to the child's handler and to the parent's handler: twice. After `child.setLevel(Level.INFO)`, `C` passes at the child and again goes to both handlers; the parent's level is not asked on the way up. `D` is logged on the parent itself, whose level is `WARNING`: dropped. B forgets the parent's handler. C reports the inherited level as the child's own, and stops `C` at the parent. D ignores the levels. E lets `D` pass.

[Read more](#logger-names-and-parents)
</details>

<br>

9. What does this code print? (Objective: Java Logging API)

```java
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

public class Q09 {
    static int calls = 0;

    static String text(String value) {
        calls++;
        return value;
    }

    public static void main(String[] args) {
        Logger logger = Logger.getLogger("quiz.nine");
        logger.setUseParentHandlers(false);
        logger.setLevel(Level.INFO);
        logger.addHandler(new Handler() {
            @Override
            public void publish(LogRecord record) {
                System.out.print(record.getMessage() + " | " + new SimpleFormatter().formatMessage(record) + " | ");
            }

            @Override
            public void flush() {
            }

            @Override
            public void close() {
            }
        });

        logger.fine(text("a"));
        logger.fine(() -> text("b"));
        logger.log(Level.FINE, text("c"), text("d"));
        logger.log(Level.INFO, "order {0} has {1} lines", new Object[] {"O-1", 2});
        logger.config(() -> text("e"));
        System.out.println(calls);
    }
}
```

- [ ] A. `order {0} has {1} lines | order O-1 has 2 lines | 3`
- [ ] B. `order O-1 has 2 lines | order O-1 has 2 lines | 3`
- [ ] C. `order {0} has {1} lines | order O-1 has 2 lines | 5`
- [ ] D. `order {0} has {1} lines | order O-1 has 2 lines | 0`
- [ ] E. `order {0} has {1} lines | order {0} has {1} lines | 3`

<details><summary>Show answer</summary>

A. The record keeps the message with its placeholders; `getMessage()` returns it unchanged. The formatter's `formatMessage` puts the parameters in. `text` is called for `a`, `c` and `d`: plain arguments are evaluated before the call, wanted or not. The suppliers for `b` and `e` are never asked, since `FINE` and `CONFIG` are below the logger's `INFO`. B thinks the logger fills in the parameters. C counts the suppliers. D thinks nothing is evaluated for a record that is dropped. E thinks nobody fills in the parameters.

[Read more](#messages-parameters-and-suppliers)
</details>

<br>

10. What does this code print? (Objective: Java Logging API)

```java
import java.util.logging.Level;
import java.util.logging.Logger;

public class Q10 {
    public static void main(String[] args) {
        Logger logger = Logger.getLogger("quiz.ten");
        logger.setLevel(Level.CONFIG);
        System.out.print(logger.isLoggable(Level.INFO) + " ");
        System.out.print(logger.isLoggable(Level.FINE) + " ");
        System.out.print(logger.isLoggable(Level.CONFIG) + " ");
        System.out.print((Level.SEVERE.intValue() < Level.WARNING.intValue()) + " ");
        logger.setLevel(Level.ALL);
        System.out.print(logger.isLoggable(Level.FINEST) + " ");
        System.out.println(Logger.getLogger("").getLevel());
    }
}
```

- [ ] A. `true false true false true INFO`
- [ ] B. `true true true false true INFO`
- [ ] C. `true false false false true INFO`
- [ ] D. `true false true true true INFO`
- [ ] E. `true false true false true null`

<details><summary>Show answer</summary>

A. With the level `CONFIG`, `INFO` and `CONFIG` itself pass and `FINE` does not. `SEVERE` is the highest level, 1000 against 900 for `WARNING`, so the comparison is `false`. `ALL` lets `FINEST` pass. The root logger, with the empty name, has the level `INFO` unless a configuration says otherwise. B puts `FINE` above `CONFIG`. C excludes the threshold itself. D turns the order of the levels round. E gives the root no level.

[Read more](#loggers-and-levels)
</details>

## Practice Lab

Write a stock audit in one file, `StockAudit.java`, that uses all five standard annotations and a logger.

1. Declare a functional interface `StockRule` with `boolean accepts(int stock)` and a default method `and`. Annotate it.
2. Declare a record `Item(String code, int stock)` whose `toString` returns the code only. Annotate the method.
3. Write a handler class that prints each record it accepts to `System.out` as level, a colon, the formatted message and, if the record carries an exception, the exception in square brackets. `new SimpleFormatter().formatMessage(record)` puts the parameters in.
4. Get a logger named `shop.stock.audit`. Cut it off from the root's handler, add yours, and set the logger's level to `CONFIG`.
5. Write `static <R extends StockRule> int firstFailing(int stock, R... rules)`: the number of the first rule, counted from 1, that rejects the stock, or 0. It throws `IllegalArgumentException("negative stock")` for a negative stock. Compile with `-Xlint:all`, read the warning, and decide which annotation removes it and why it is allowed here.
6. In a second top-level class in the same file, write a method `passes(int stock)`, deprecated since version 2.0, with a Javadoc comment that names the replacement. Call it from a method of `StockAudit`, read the warning, and silence it for that one method.
7. Write `static String describe(Item item)` that counts its calls in a static field and returns a text such as `KB-21 has stock 3`.
8. In `main`, check the items `KB-21` with stock 3, `MS-10` with stock -1 and `HD-5` with stock 40 against three rules: more than 0, at least 5, at most 500. For each item log at `FINE` a description, built by a supplier; then at `INFO` the text `checking {0} with {1} rules`, with parameters.
9. If a rule fails, log at `WARNING` which one, and note the finding. If all pass, log at `CONFIG` `passed: ` and the description, built by a supplier. If the check throws, log at `SEVERE` with the exception, and note an error.
10. Print the findings, the number of descriptions built, and the result of the old check for `KB-21`. Before you run it: how many descriptions are built, and which of the three `FINE` records appears?

Try it before you open the model solution in [`solution/StockAudit.java`](solution/StockAudit.java). The expected output is at its top.

## What Next

[Unit 42](../42-exam-simulation/unit-42.md) is the exam simulation: questions across all the units, under exam conditions.
