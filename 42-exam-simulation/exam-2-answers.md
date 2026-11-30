[Index](../README.md) | [Unit 42](unit-42.md) | [Questions](exam-2.md)

# Mock Exam 2: Answers

Open this page only after the 120 minutes. Count one point for each question answered exactly as keyed; 34 points or more is a pass. Every key is confirmed by the course's verifier: the code of question 7 is the file `exam-2/Q07.java`, which states at its top what the compiler or the program must do. For each question you missed, read why your option is wrong, and follow the link to the section that teaches the rule.

## Question 1

**Answer:** C

Objective: Working with Streams and Lambda Expressions

- **A.** `range(1, 5)` stops before 5: 1 + 2 + 3 + 4.
- **B.** `rangeClosed(1, 5)` includes 5: the odd numbers are 1, 3 and 5.
- **C.** `range` leaves out its end, `rangeClosed` includes it. An empty stream has no average. `mapToInt` gives 1 and 3, summed as doubles. `boxed()` makes a `Stream<Integer>`, which can be sorted and collected to a list.
- **D.** The average of nothing is an empty `OptionalDouble`, not 0.
- **E.** The sum of a `DoubleStream` is a `double`.

[Read more](../30-advanced-streams-and-parallel-processing/unit-30.md)

## Question 2

**Answer:** B, D

Objective: Working with Arrays and Collections

- **A.** A list of strings is not a list of objects: through `a`, an `Integer` could be added to it.
- **B.** A wildcard accepts a list of any element type.
- **C.** An array of a generic type cannot be created, because the array could not check what is stored in it.
- **D.** The diamond takes the type arguments from the declaration, nested ones included.
- **E.** A type argument must be a reference type: `List<Integer>`.

[Read more](../24-maps-and-generics/unit-24.md)

## Question 3

**Answer:** A, B, E

Objective: Using Object-Oriented Concepts in Java

- **A.** A public field is visible everywhere.
- **B.** A protected field is inherited by a subclass in another package.
- **C.** Without a modifier, a field is visible in its own package only, also for subclasses.
- **D.** Outside the package, a subclass may reach a protected member only through a reference of its own type or of a subtype, not through a plain `Item`.
- **E.** The reference is of type `Offer`, the class that is doing the access.

[Read more](../12-access-control-and-encapsulation/unit-12.md)

## Question 4

**Answer:** B

Objective: Handling Date, Time, Text, Numeric and Boolean Values

- **A.** The day in between has 23 hours. Adding 24 real hours arrives at 13:00 on the clock.
- **B.** `plusDays` works on the calendar: same local time next day. `plusHours` works on the time line: 24 hours later the clock shows 13:00. A local time inside the gap does not exist and is moved forward by the length of the gap, with the summer offset.
- **C.** `plusDays(1)` keeps the local time.
- **D.** 02:30 did not exist on that day in that zone.
- **E.** `ZonedDateTime.of` adjusts such a time; it does not throw.

[Read more](../31-date-time/unit-31.md)

## Question 5

**Answer:** E

Objective: Implementing Localization

- **A.** `toString` of a locale joins language and country with an underscore. The hyphen is the form of the language tag.
- **B.** `toLanguageTag()` uses a hyphen.
- **C.** The numbers in braces are positions in the argument list, counted from 0: `{1}` is `KB`.
- **D.** `dd` and `MM` give two digits each, and `yy` the last two of the year.
- **E.** A locale is language plus country, printed with an underscore, and as a tag with a hyphen. `MessageFormat` puts argument 1 and argument 0 where their numbers stand.

[Read more](../32-formatting-locales-and-resources/unit-32.md)

## Question 6

**Answer:** B, D

Objective: Working with Streams and Lambda Expressions

- **A.** The first element, 1, fails the test.
- **B.** On an empty stream `allMatch` is true: there is no element that fails.
- **C.** The 3 matches, so "none" is false.
- **D.** After sorting, the first element is the smallest.
- **E.** Nothing passes the filter; the optional is empty.

[Read more](../28-stream-pipelines/unit-28.md)

## Question 7

**Answer:** C

Objective: Using Object-Oriented Concepts in Java

- **A.** The class is not immutable: its getter hands out the array itself, and it keeps the caller's list.
- **B.** The constructor cloned the array, so the change to `raw` does not reach the object.
- **C.** The clone in the constructor protects against `raw[0] = 9`. But `parts()` returns the internal array, and the caller writes 7 into it. The list was stored without a copy, so the caller's `add` shows. `final` fixes the references, not the objects.
- **D.** `money.parts()[0] = 7` writes into the object's own array.
- **E.** The object and the caller share one list.

[Read more](../12-access-control-and-encapsulation/unit-12.md)

## Question 8

**Answer:** A

Objective: Using Object-Oriented Concepts in Java

- **A.** The lambda supplies `cents()`; the default method adds ten percent through the private helper. `Book` overrides the default and calls the interface's version with `Priced.super.withTax()`. A field of an interface is a public static constant.
- **B.** `Book` overrides `withTax()`, and the object decides which method runs.
- **C.** The private method is called by the default method and adds 20.
- **D.** It can, with a body; default and static methods of the interface may call it.
- **E.** It has one abstract method. Default, private and static methods do not count.

[Read more](../14-abstract-classes-and-interfaces/unit-14.md)

## Question 9

**Answer:** B

Objective: Using Java I/O API

- **A.** An object that is reached twice is written once; the copy has one `Tag` with two references to it, as the original.
- **B.** The shape of the object graph is kept. The copy is made of new objects, equal in content. A transient field is not written and comes back as `null`, since no initializer runs. A `Thread` is not serializable, and reaching it while writing throws.
- **C.** Reading creates new objects; nothing is shared with the originals.
- **D.** Field initializers of a serializable class do not run when an object is read.
- **E.** The field is declared as `Object`, but what counts is the object in it, and a `Thread` cannot be serialized.

[Read more](../35-serialization/unit-35.md)

## Question 10

**Answer:** D

Objective: Handling Date, Time, Text, Numeric and Boolean Values

- **A.** A compound assignment contains a cast to the type of the left side; it compiles and wraps round.
- **B.** A `byte` holds -128 to 127. 200 wraps round to 200 - 256.
- **C.** Both factors are `int`s, so the product is computed as an `int` and overflows before it is widened to `long`.
- **D.** 200 wraps to -56. `MAX_VALUE + 1` is `MIN_VALUE`. The `int` product overflows to a negative number. `5 / 2` is 2, plus 2.5. A cast to `int` cuts off towards zero.
- **E.** `5 / 2` with two `int`s is 2, and the cast of -3.9 is -3, not the next lower number.

[Read more](../04-operators-casting-and-promotion/unit-04.md)

## Question 11

**Answer:** A, C

Objective: Managing Concurrent Code Execution

- **A.** `invokeAny` returns the result of one task that completed, not a `Future`.
- **B.** The lambda is a `Runnable`; the `Future` of a `Runnable` gives `null`.
- **C.** `invokeAll` returns only when all tasks have completed, so every future in its list is done.
- **D.** After `shutdown()`, new tasks are refused with a `RejectedExecutionException`.
- **E.** A fixed thread pool cannot schedule; that takes `Executors.newScheduledThreadPool`.

[Read more](../37-executors-and-synchronization/unit-37.md)

## Question 12

**Answer:** B

Objective: Controlling Program Flow

- **A.** 80 / 10 is 8, which is more than 5, so the conditional yields 5.
- **B.** The arrow form has no fall-through. A block gives its value with `yield`. 100 is not greater than 100, so the second `yield` of `HIGH` is reached.
- **C.** The test is `amount > 100`, and the amount is exactly 100.
- **D.** `yield` ends the block at once; the two are alternatives, not a sum.
- **E.** A switch expression over an enum is exhaustive when every constant has a label.

[Read more](../06-decisions-and-switch-expressions/unit-06.md)

## Question 13

**Answer:** A, E

Objective: Handling Exceptions

- **A.** `ArithmeticException` is an unchecked exception.
- **B.** `IOException` extends `Exception` directly; it is checked.
- **C.** The cause is the `Error` that was passed to the constructor, and `Error` is not an `Exception`.
- **D.** `StackOverflowError` is an `Error`; both `Error` and `Exception` extend `Throwable`, side by side.
- **E.** `NumberFormatException` is a subclass of `IllegalArgumentException`.

[Read more](../18-exception-basics/unit-18.md)

## Question 14

**Answer:** D

Objective: Packaging and Deploying Java Code

- **A.** Providers need not be required to be found. `ServiceLoader` looks through all modules on the module path.
- **B.** A public static method `provider()` without parameters takes precedence over the constructor.
- **C.** The loader creates one object for each provider class, in one way.
- **D.** Both provider modules are found, though `pay.app` requires neither. For `Card`, the loader calls `provider()`. The requirements of `pay.app` are `pay.api` and the implicit `java.base`.
- **E.** The provider modules are not requirements of `pay.app`. That is the point of a service.

[Read more](../39-jpms-services-and-reflection/unit-39.md#what-makes-a-class-a-provider)

## Question 15

**Answer:** A

Objective: Managing Concurrent Code Execution

- **A.** The second task is still waiting behind the first and is cancelled before it starts. `cancel(true)` interrupts the running task. A cancelled future counts as done, and `get()` on it throws `CancellationException`.
- **B.** A task that has not started can be cancelled, with `true` or `false` as argument.
- **C.** `isDone()` is true for every future that has completed in any way: normally, with an exception, or by cancellation.
- **D.** A cancelled future never hands out a result.
- **E.** `get()` on a cancelled future throws `CancellationException`, an unchecked exception.

[Read more](../37-executors-and-synchronization/unit-37.md)

## Question 16

**Answer:** B

Objective: Handling Exceptions

- **A.** A resource that was opened is closed, also when a later one fails to open.
- **B.** `a` opens. The constructor of `b` throws: `c` is never created, the body never runs, and `a`, the only resource opened, is closed before the `catch` block. Its `close()` threw nothing, so nothing is suppressed.
- **C.** The resources are opened in order, and the first failure ends the opening.
- **D.** `b` was never assigned, so there is nothing to close.
- **E.** `close()` of `a` returned normally; there is no suppressed exception.

[Read more](../19-try-with-resources/unit-19.md)

## Question 17

**Answer:** E

Objective: Handling Date, Time, Text, Numeric and Boolean Values

- **A.** Strings are immutable. `code.strip()` returns a new string, and `code` keeps its 8 characters.
- **B.** `substring(3)` starts at index 3, after the hyphen at index 2.
- **C.** Indexes start at 0: the hyphen of `KB-21` is at index 2.
- **D.** An empty string is blank: it contains nothing but white space, namely nothing.
- **E.** `clean` is `KB-21`. `substring(3)` is `21`; the first two characters twice are `KBKB`; the hyphen is at index 2; the last character is `1`. `code` is unchanged.

[Read more](../03-strings-text-blocks-and-wrappers/unit-03.md)

## Question 18

**Answer:** A

Objective: Handling Date, Time, Text, Numeric and Boolean Values

- **A.** Every method of `StringBuilder` used here changes the same object and returns it, so `first` and `second` are one object. Reversed, the first three characters are `12-`; they are deleted, and the text is reversed back. `StringBuilder` does not override `equals`, so it compares references; `compareTo` and the strings compare the characters.
- **B.** `insert(0, "#")` changed the object that `first` refers to as well.
- **C.** `append` and `insert` return `this`, not a copy.
- **D.** `equals` of `StringBuilder` is the one inherited from `Object`.
- **E.** The delete between the two reversals removes the last three characters.

[Read more](../05-math-stringbuilder-and-precedence/unit-05.md)

## Question 19

**Answer:** B

Objective: Packaging and Deploying Java Code

- **A.** The launcher is not told which class to start: the JAR records none, and the command names none.
- **B.** `--module` with a module name alone works only if the JAR was packed with `--main-class`. Otherwise the command must say `--module report.app/report.app.Main`.
- **C.** The JAR is in `mods`, which is on the module path.
- **D.** `module report.app { }` is legal; it requires `java.base` and exports nothing.
- **E.** `-jar` puts the JAR on the class path; a module is started with `--module`.

[Read more](../40-jars-and-runtime-images/unit-40.md#modular-jars)

## Question 20

**Answer:** E

Objective: Using Object-Oriented Concepts in Java

- **A.** No default method is used: the abstract method of the superclass comes first, and it has no body.
- **B.** The order of the interfaces after `implements` never decides anything.
- **C.** That alone would be a conflict, but here the class also inherits `name()` from its superclass, and a class method wins over interface defaults. The trouble is that this method is abstract.
- **D.** The compiler finds the missing implementation.
- **E.** The method inherited from the class `Device` takes precedence over both defaults, and it is abstract. A concrete class must implement it, for example with `return Printer.super.name();`.

[Read more](../14-abstract-classes-and-interfaces/unit-14.md)

## Question 21

**Answer:** A, C

Objective: Using Object-Oriented Concepts in Java

- **A.** A record is final without saying so, and it is in the `permits` list.
- **B.** A permitted subtype must itself be `final`, `sealed` or `non-sealed`.
- **C.** `non-sealed` opens this branch of the hierarchy again, which is allowed.
- **D.** `Dot` is not named after `permits`.
- **E.** An enum is final, but `Triangle` is not in the `permits` list either.

[Read more](../17-records-sealed-and-patterns/unit-17.md)

## Question 22

**Answer:** C

Objective: Working with Arrays and Collections

- **A.** `floorKey` gives the greatest key that is less than or equal to the argument: 20.
- **B.** `higherKey` is strictly greater; there is no key above 30, and the answer is `null`.
- **C.** `headMap(20)` holds the keys below 20, without 20 itself. The descending view starts with the greatest key. `pollFirstEntry` returns the smallest entry and removes it.
- **D.** The upper bound of `headMap` is exclusive.
- **E.** `pollFirstEntry` removes the entry it returns.

[Read more](../24-maps-and-generics/unit-24.md)

## Question 23

**Answer:** D

Objective: Using Object-Oriented Concepts in Java

- **A.** The compiler chooses among overloads by the declared types: `text` is declared as `Object`, and `Printer` has no method for `Integer`.
- **B.** Once the overload `print(Object)` is chosen, the object's class decides which body runs: `Fancy` overrides it.
- **C.** Through a `Printer` variable, only the methods of `Printer` can be chosen; 5 is boxed and passed to `print(Object)`.
- **D.** Two steps for each call. At compile time, the overload is picked from the methods of the declared type using the declared argument types. At run time, an overriding method of the object's class is used. Only after the cast is `print(Integer)` among the candidates.
- **E.** A `String` literal selects `print(String)`, which `Fancy` does not override.

[Read more](../13-inheritance-and-polymorphism/unit-13.md)

## Question 24

**Answer:** A, C, E

Objective: Working with Arrays and Collections

- **A.** `b` is sorted: 1, 2, 3. The value 2 is at index 1.
- **B.** A clone is another object, arrays inherit `equals` from `Object`, and after sorting the contents differ too.
- **C.** The arrays are compared element by element; at the first difference, 2 is less than 3.
- **D.** -1 means no difference. Here the arrays differ at index 0, and that index is returned.
- **E.** The first size is the number of rows; each row is an array of 3, filled with zeros.

[Read more](../20-arrays/unit-20.md)

## Question 25

**Answer:** D

Objective: Working with Arrays and Collections

- **A.** `Arrays.asList` is a view of the array: `set` on the list writes into the array.
- **B.** The view sees later changes of the array too: `view.get(1)` is `y`.
- **C.** `List.of(array)` copies the elements at that moment and keeps `a`.
- **D.** The list from `Arrays.asList` and the array are the same storage, in both directions; its size is fixed, so `add` throws. `List.of` and `new ArrayList<>(...)` copy. A `subList` is a view as well: clearing it removes those elements from `copy`.
- **E.** `add` on a list from `Arrays.asList` throws `UnsupportedOperationException`, and it would not touch `copy`.

[Read more](../21-lists-and-arraylist/unit-21.md)

## Question 26

**Answer:** D

Objective: Using Object-Oriented Concepts in Java

- **A.** The switch is on `status.next()`, and after `PAID` comes `SHIPPED`.
- **B.** `compareTo` of an enum is the difference of the ordinals: 1 - 2.
- **C.** `valueOf` needs the exact name of the constant, capitals included.
- **D.** After `SHIPPED` the method wraps round to `NEW`. Enum constants are single objects, so `==` is safe. `valueOf("paid")` finds no constant and throws `IllegalArgumentException`.
- **E.** The remainder operator brings the index back to 0.

[Read more](../15-object-lifecycle-nested-types-and-enums/unit-15.md)

## Question 27

**Answer:** A, D

Objective: Working with Streams and Lambda Expressions

- **A.** Two parameters with inferred types, and an expression whose `int` value is boxed.
- **B.** A block body must `return` a value when the function has a result.
- **C.** The expression is an `int`, and a `Supplier<String>` must give a `String`.
- **D.** `run()` returns nothing. A method call is allowed as the body; its result is thrown away.
- **E.** `test` must return a `boolean`.

[Read more](../26-functional-interfaces-and-lambdas/unit-26.md)

## Question 28

**Answer:** C

Objective: Using Object-Oriented Concepts in Java

- **A.** Static methods are not overridden. The call `name()` inside `Shop` is bound to `Shop.name()` when the class is compiled.
- **B.** `kind()` is an instance method; the object is a `Bakery`, whatever the type of the variable or of a cast.
- **C.** `Bakery.name()` hides `Shop.name()`; which one is called depends on the class named or implied at the call, and inside `Shop` that is `Shop`. `kind()` is overridden and chosen by the object.
- **D.** `Bakery.name()` names the method of `Bakery` directly.
- **E.** It can; that is called hiding. What is not allowed is `@Override` on it.

[Read more](../10-static-members-and-initialization/unit-10.md)

## Question 29

**Answer:** B

Objective: Using Object-Oriented Concepts in Java

- **A.** The cast to the interface compiles, because some subclass of `Animal` could implement it; at run time the object is a plain `Animal`, and the cast fails.
- **B.** The object is an `Animal` and nothing more: it is neither a `Dog` nor `Movable`, and both casts throw. `null` can be cast to any reference type, and `instanceof` is false for `null`.
- **C.** `instanceof` asks about the object, and there is none.
- **D.** A cast from a class that is not final to an interface is always allowed by the compiler.
- **E.** Casting `null` and testing it with `instanceof` are both harmless.

[Read more](../16-casting-and-instanceof/unit-16.md)

## Question 30

**Answer:** C

Objective: Handling Date, Time, Text, Numeric and Boolean Values

- **A.** A `Duration` prints in hours, minutes and seconds: `PT2H30M`.
- **B.** `toHours()` gives the whole hours, cut off, not rounded.
- **C.** `normalized()` turns 14 months into 1 year and 2 months and leaves the days alone, since a month has no fixed number of days. A `LocalTime` wraps round midnight. From 1 March back to 1 February 2025 is minus 28 days.
- **D.** Days are never turned into months by `normalized()`.
- **E.** `between(start, end)` is negative when the end is before the start.

[Read more](../31-date-time/unit-31.md)

## Question 31

**Answer:** C, E

Objective: Handling Date, Time, Text, Numeric and Boolean Values

- **A.** A `long` value is not narrowed to `int` without a cast, however small it is.
- **B.** `1.5` is a `double`; a `float` literal needs the suffix `f`.
- **C.** An `int` constant that fits the range of `char` may be assigned to it.
- **D.** The constant 128 is outside the range of `byte`.
- **E.** Underscores between digits and an exponent are legal in a `double` literal.

[Read more](../02-values-and-primitive-types/unit-02.md)

## Question 32

**Answer:** A

Objective: Using Object-Oriented Concepts in Java

- **A.** Java passes copies of values, and for objects the value is the reference. Changing the object through the copy shows outside: `values[0]++`, `append`, `more[0] = 9`. Assigning to a parameter does not. An array passed for a varargs parameter is used as it is.
- **B.** `number` in `main` is another variable than the parameter.
- **C.** Giving a parameter a new object does not change what the caller's variable refers to.
- **D.** `word += "?"` creates a new string and stores it in the parameter only.
- **E.** The method received the caller's array as `more`, not a copy.

[Read more](../09-methods-and-parameter-passing/unit-09.md)

## Question 33

**Answer:** B, D

Objective: Controlling Program Flow

- **A.** The body can never run, and the compiler rejects it as unreachable.
- **B.** An `if` with a constant condition is allowed on purpose, so that code can be switched off.
- **C.** The loop has no condition and no `break`; the statement after it is unreachable.
- **D.** The body of a do-while always runs once, and the loop then ends normally.
- **E.** On the path where the condition is false, `k` has no value.

[Read more](../07-loops-labels-and-assertions/unit-07.md)

## Question 34

**Answer:** A

Objective: Working with Arrays and Collections

- **A.** `reversed()` at the end turns the whole comparison round: by price descending and, for equal prices, by name descending. In the second sort only the names are reversed: price ascending, then `b` before `a`.
- **B.** `reversed()` applies to everything before it, the price as well as the name.
- **C.** With `Comparator.reverseOrder()` for the names, `b` comes before `a`.
- **D.** The first sort is reversed as a whole, so the cheapest product comes last.
- **E.** The second comparator sorts by price ascending.

[Read more](../23-sets-queues-and-ordering/unit-23.md)

## Question 35

**Answer:** D

Objective: Using Java I/O API

- **A.** With `APPEND`, the new line is added after the two that are there.
- **B.** `Files.copy` does not overwrite an existing file unless `REPLACE_EXISTING` is given.
- **C.** `Files.delete` removes a folder only if it is empty.
- **D.** Three lines after the append. The second copy finds the target present. The folder is not empty. `deleteIfExists` returns `false` for the file that is already gone, and `true` for the folder, now empty.
- **E.** `deleteIfExists` reports a missing file by returning `false`; it is `Files.delete` that throws.

[Read more](../33-paths-and-files/unit-33.md)

## Question 36

**Answer:** C

Objective: Packaging and Deploying Java Code

- **A.** The descriptors are checked on their own; what the classes do does not matter.
- **B.** `transitive` passes a requirement on to others; it does not excuse a cycle.
- **C.** Requirements between modules may not form a cycle. One direction must go, if need be by moving the shared types into a third module.
- **D.** The compiler reports it.
- **E.** Nearly every module does both.

[Read more](../38-modules-and-packages/unit-38.md#module-descriptor-mechanics)

## Question 37

**Answer:** A, C

Objective: Implementing Localization

- **A.** The currency format adds the sign, groups the thousands and shows two decimals.
- **B.** The compact format shows no decimals unless told to; 1500 becomes `2K`.
- **C.** `parse` reads as far as the text is a number and ignores the rest. It throws only if the text does not begin with a number.
- **D.** The formats round half to even: 2.5 becomes `2`.
- **E.** The ISO form has two digits for month and day: `2025-03-09`.

[Read more](../32-formatting-locales-and-resources/unit-32.md)

## Question 38

**Answer:** E

Objective: Working with Streams and Lambda Expressions

- **A.** `skip(1)` drops the first element of the sorted stream, the `d`.
- **B.** The sort is in reverse order: d, c, b, a.
- **C.** `limit(2)` lets two elements through.
- **D.** `iterate` starts with the seed itself: 1, 2, 4, 8, 16.
- **E.** `flatMap` gives b, a, d, c, a; `distinct` removes the second `a`; sorted in reverse it is d, c, b, a; without the first, the next two are c and b. The five powers of two add up to 31.

[Read more](../28-stream-pipelines/unit-28.md)

## Question 39

**Answer:** A

Objective: Controlling Program Flow

- **A.** `|` binds tighter than `&&`, so the first line is `check(false) && (...)`: the left side is false and the rest is skipped. `||` stops after a true left side. Two calls in all. The pattern variable `s` is usable where the test is known to be true.
- **B.** `&&` and `||` do not evaluate their right side when the left side decides the result.
- **C.** The expression is not `(check(false) && check(true)) | check(true)`: `|` has higher precedence than `&&`.
- **D.** With the left side of `&&` false, neither of the two calls on the right runs.
- **E.** With a negated test, the pattern variable is in scope exactly where the test succeeded: in the `else` branch.

[Read more](../16-casting-and-instanceof/unit-16.md)

## Question 40

**Answer:** E

Objective: Controlling Program Flow

- **A.** The condition `i++ < 2` compares the old value: with `i` at 2 it is false, but only after the body ran for 0, 1 and 2, and `i` ends as 3.
- **B.** For `a == 2`, `continue` skips the rest of the body. The update part still runs.
- **C.** After the pair (2, 5) is skipped, the next pair is (4, 4), and 4 < 4 is false.
- **D.** The last test of `i++ < 2` increments `i` once more, to 3.
- **E.** The do-while body runs for 0, 1, 2. The for loop sees the pairs (0, 6), which is added, and (2, 5), which is skipped; (4, 4) ends it.

[Read more](../07-loops-labels-and-assertions/unit-07.md)

## Question 41

**Answer:** C

Objective: Managing Concurrent Code Execution

- **A.** The lock is reentrant: the thread that holds it may take it again.
- **B.** Each `lock()` by the holder is counted.
- **C.** `main` holds the lock twice. `tryLock()` in the other thread does not wait and returns `false`. One `unlock()` leaves the lock held; the second frees it. A third, by a thread that does not hold the lock, throws.
- **D.** Another thread cannot get a lock that is held.
- **E.** Two `lock()` calls need two `unlock()` calls.

[Read more](../37-executors-and-synchronization/unit-37.md)

## Question 42

**Answer:** A

Objective: Packaging and Deploying Java Code

- **A.** On the class path, a module descriptor is ignored. All the classes are in the unnamed module, where every public class can be used, exported or not.
- **B.** A modular JAR is a named module only on the module path.
- **C.** `exports` has no effect for code on the class path.
- **D.** There is no module boundary to enforce here.
- **E.** It can, and then it behaves like any other JAR.

[Read more](../40-jars-and-runtime-images/unit-40.md#the-unnamed-module)

## Question 43

**Answer:** C

Objective: Handling Exceptions

- **A.** The exception thrown in the inner `finally` replaces the one from the `try` block; the first is lost.
- **B.** Only one exception leaves the inner statement, and only one `catch` block handles it.
- **C.** The inner `finally` runs and throws `IllegalArgumentException`, which takes the place of the `IllegalStateException`. It is not an `IllegalStateException`, so the second `catch` handles it. The outer `finally` runs last.
- **D.** A `finally` block runs before the exception travels further.
- **E.** `IllegalArgumentException` is a `RuntimeException` and is caught by the second block.

[Read more](../18-exception-basics/unit-18.md)

## Question 44

**Answer:** D

Objective: Using Object-Oriented Concepts in Java

- **A.** The accessor `x()` is overridden and returns ten times the field. A record pattern takes its values from the accessors too.
- **B.** `toString` of a record prints the fields, and the field holds 5.
- **C.** `equals` compares the fields: 5 and -1 in both.
- **D.** The compact constructor replaces a negative `x` by 5 before the field is set. The accessor gives 50; `toString` and `equals` use the fields; the pattern calls the accessors. Two objects were created.
- **E.** Deconstruction in a pattern calls `x()`, which gives 50.

[Read more](../17-records-sealed-and-patterns/unit-17.md)

## Question 45

**Answer:** B

Objective: Working with Streams and Lambda Expressions

- **A.** A list has an encounter order, and `findFirst`, `toList` and `forEachOrdered` respect it in a parallel stream too.
- **B.** `findFirst` gives the first element in encounter order that passes the filter. Addition with the identity 0 gives the same sum however the work is split. `toList` keeps the order. `forEachOrdered` calls the action in order, one element at a time. `sequential()` switches the whole pipeline back.
- **C.** The last call to `parallel()` or `sequential()` decides for the whole pipeline.
- **D.** `forEachOrdered` follows the encounter order: 2, 4, 6.
- **E.** A parallel stream does not reverse or regroup the order of its source.

[Read more](../30-advanced-streams-and-parallel-processing/unit-30.md)

## Question 46

**Answer:** A

Objective: Working with Streams and Lambda Expressions

- **A.** `teeing` sends every element to two collectors and joins their results: a count of 4 and an `Optional` with 9. The statistics give the sum 24 and the average 6.0 as a `double`. A set keeps one 9.
- **B.** `counting` counts elements, duplicates included.
- **C.** `getAverage()` returns a `double`.
- **D.** A set has no duplicates.
- **E.** `teeing` is one collector, made of two.

[Read more](../29-collectors-and-optional/unit-29.md)

## Question 47

**Answer:** E

Objective: Handling Exceptions

- **A.** The code does not compile.
- **B.** That is what would happen without the second `catch`; with it, the compiler stops.
- **C.** At most one `catch` block runs for an exception, and this code does not compile.
- **D.** Any number of `catch` blocks may come before `finally`.
- **E.** `FileNotFoundException` is a subclass of `IOException`; the first block takes it. The subclass must come first.

[Read more](../18-exception-basics/unit-18.md)

## Question 48

**Answer:** A, C, E

Objective: Working with Streams and Lambda Expressions

- **A.** `andThen` runs the first function and then the argument: 5 * 2, then + 3.
- **B.** `compose` runs its argument first: 5 + 3, then * 2, which is 16.
- **C.** `ab` is not empty, and it is shorter than 3.
- **D.** `minBy` returns the smaller of the two: 2.
- **E.** `identity` returns its argument, and `twice` doubles it.

[Read more](../26-functional-interfaces-and-lambdas/unit-26.md)

## Question 49

**Answer:** E

Objective: Managing Concurrent Code Execution

- **A.** `run()` is an ordinary method call: the code runs in the calling thread, `main`.
- **B.** Calling `run()` does not start the thread; it is still `NEW`.
- **C.** `join()` returns when the thread has ended.
- **D.** A thread can be started once. A second `start()` throws `IllegalThreadStateException`.
- **E.** `run()` executes the task in `main` and leaves the thread `NEW`. `start()` runs it in the thread named `worker`. After `join()` the thread is `TERMINATED`, and it cannot be started again.

[Read more](../36-threads-and-virtual-threads/unit-36.md)

## Question 50

**Answer:** A, B

Objective: Using Java I/O API

- **A.** Three lines: `a`, an empty one, and `b`. The last line needs no line break after it.
- **B.** `read()` returns the next byte as an `int`, 65, which is the code of `A`.
- **C.** At the end of the input, `readLine()` returns `null`, and an empty text is at its end at once.
- **D.** The end of a stream is reported as -1.
- **E.** The letter e with an acute accent is one `char` and two bytes in UTF-8.

[Read more](../34-byte-and-character-io/unit-34.md)
