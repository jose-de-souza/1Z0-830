[Index](../README.md) | [Unit 42](unit-42.md) | [Questions](exam-3.md)

# Mock Exam 3: Answers

Open this page only after the 120 minutes. Count one point for each question answered exactly as keyed; 34 points or more is a pass. Every key is confirmed by the course's verifier: the code of question 7 is the file `exam-3/Q07.java`, which states at its top what the compiler or the program must do. For each question you missed, read why your option is wrong, and follow the link to the section that teaches the rule.

## Question 1

**Answer:** A, D

Objective: Working with Streams and Lambda Expressions

- **A.** Default methods do not count.
- **B.** A functional interface has exactly one.
- **C.** With no abstract method there is nothing for a lambda to implement.
- **D.** A method that `Object` already has as a public method does not count, and static methods do not either.
- **E.** The annotation is for interfaces. A lambda can never stand for a class.

[Read more](../26-functional-interfaces-and-lambdas/unit-26.md)

## Question 2

**Answer:** B, C

Objective: Using Object-Oriented Concepts in Java

- **A.** An object of an inner class needs an object of the outer class to belong to.
- **B.** The outer object comes first, then `.new`.
- **C.** A static nested class is created like a top-level class, with its qualified name.
- **D.** A static nested class has no outer object; `.new` on an instance is not allowed for it.
- **E.** Outside `Outer`, the type must be written as `Outer.Inner`, unless it is imported.

[Read more](../15-object-lifecycle-nested-types-and-enums/unit-15.md)

## Question 3

**Answer:** D

Objective: Working with Streams and Lambda Expressions

- **A.** A stream can be traversed once. A second terminal operation on it throws `IllegalStateException`.
- **B.** After `sorted()`, the first element is `a`.
- **C.** Each call of `source.get()` makes a new stream with both elements; `findFirst` on one does not affect the other.
- **D.** `count()` consumed the stream, so `forEach` on it fails. A supplier gives a fresh stream each time it is asked.
- **E.** It can. What it cannot be is used twice.

[Read more](../28-stream-pipelines/unit-28.md)

## Question 4

**Answer:** E

Objective: Implementing Localization

- **A.** Before the base bundle is used, the default locale gets its turn, and for German a bundle exists.
- **B.** The search goes on with the default locale and ends with the base bundle.
- **C.** `getLocale()` gives the locale of the bundle that was found, not the one asked for.
- **D.** A key that the German bundle lacks is looked up in its parent, the base bundle.
- **E.** Nothing exists for `fr_FR` or `fr`, so the search tries the default locale, `de_DE`, then `de`, and finds `Shop_de`. Its parent is the base bundle, which supplies `open`. Asking for `Locale.ROOT` gives the base bundle itself.

[Read more](../32-formatting-locales-and-resources/unit-32.md)

## Question 5

**Answer:** D

Objective: Working with Arrays and Collections

- **A.** `add` returns `false` when the element is already in the set.
- **B.** A `LinkedHashSet` keeps the order of insertion: `c` was added before `a`.
- **C.** `ceiling(4)` is the smallest element that is greater than or equal to 4: 5.
- **D.** `retainAll` keeps the elements that are also in the argument, in the set's own order. A `TreeSet` is sorted: the first is 1, the ceiling of 4 is 5, and `headSet(3, true)` includes the 3.
- **E.** The second argument `true` makes the bound inclusive.

[Read more](../23-sets-queues-and-ordering/unit-23.md)

## Question 6

**Answer:** A

Objective: Working with Streams and Lambda Expressions

- **A.** The three-argument `iterate` stops when the test fails, at 81. `takeWhile` ends at the first element that fails the test; `dropWhile` starts there and passes everything after it, the later 1 included.
- **B.** The test `n < 40` is applied before an element is handed on; 81 fails it.
- **C.** `takeWhile` and `dropWhile` are not filters. They decide once, at the first element that fails.
- **D.** After the first failing element, `dropWhile` no longer tests anything.
- **E.** `limit(3)` cuts the stream after three elements.

[Read more](../28-stream-pipelines/unit-28.md)

## Question 7

**Answer:** D

Objective: Using Object-Oriented Concepts in Java

- **A.** The first label matches a circle with radius 0, and it comes before the general one.
- **B.** The third label matches when both points have the same `x`, as they do: 1 and 1.
- **C.** The guard `radius == 0` is false for a radius of 2.
- **D.** Record patterns can be nested and mixed with `var` and plain type patterns. A guarded label is tried first and falls to the next label when its guard is false. Each record type ends with an unguarded label, so the switch is exhaustive.
- **E.** The two permitted types are covered by the unguarded labels `Circle circle` and `Rect rect`.

[Read more](../17-records-sealed-and-patterns/unit-17.md)

## Question 8

**Answer:** D

Objective: Handling Date, Time, Text, Numeric and Boolean Values

- **A.** `plusMonths` does not run over into the next month; it stops at the last day of February.
- **B.** One day after 31 December is 1 January of the next year.
- **C.** Adding two hours to 23:00 passes midnight, and a `LocalDateTime` moves to the next day.
- **D.** 31 January plus one month is 28 February 2025. The first of that month was a Saturday. Seconds that are zero are not printed. 2024 is a leap year.
- **E.** `toString` leaves out the seconds when they are zero.

[Read more](../31-date-time/unit-31.md)

## Question 9

**Answer:** D

Objective: Using Object-Oriented Concepts in Java

- **A.** Strings compare by their characters: `p` comes after `a`, so `pear` is the greater.
- **B.** Type arguments exist for the compiler only. At run time there is one class `Box`.
- **C.** `map` applies the function and wraps the result, the length 2.
- **D.** The bound `T extends Comparable<T>` allows `compareTo`. `map` has a type parameter of its own for the result. `List.of(1, 2.5)` is a list of numbers, accepted by `? extends Number`. Both boxes are objects of the same class.
- **E.** The compiler infers a common supertype for the elements, and the method accepts any list of numbers.

[Read more](../24-maps-and-generics/unit-24.md)

## Question 10

**Answer:** B

Objective: Using Object-Oriented Concepts in Java

- **A.** `header()` inside `body()` is the overriding method: it returns `*SALES`, six characters.
- **B.** An abstract class has constructors, called by its subclasses; an anonymous class passes the arguments in the `new` expression. `render()` is final and calls the methods of the actual object.
- **C.** `header()` returns the title in upper case.
- **D.** `new Report(...) { ... }` creates an object of an anonymous subclass that implements the abstract method.
- **E.** Only `render()` is final. `header()` may be overridden.

[Read more](../14-abstract-classes-and-interfaces/unit-14.md)

## Question 11

**Answer:** A, C

Objective: Working with Streams and Lambda Expressions

- **A.** `ofNullable` turns `null` into an empty optional. `Optional.of(null)` would throw.
- **B.** When the mapping function returns `null`, the result is an empty optional.
- **C.** For an empty optional, `orElseGet` calls the supplier.
- **D.** `x` is not empty, so the filter leaves an empty optional.
- **E.** `flatMap` returns the optional that the function gives, and that one is empty.

[Read more](../29-collectors-and-optional/unit-29.md)

## Question 12

**Answer:** A

Objective: Packaging and Deploying Java Code

- **A.** `open module` opens every package of the module to reflection at run time, the ones that are not exported too. The descriptor still lists one `exports` directive: `import shop.data.secret.Vault;` would not compile in another module.
- **B.** That would happen in a module that is not open. Here every package is open.
- **C.** `Class.forName` finds any class of a module that the caller's module reads. Whether its members can be used is another question.
- **D.** The descriptor reports that the module was declared with `open`.
- **E.** Opening is not exporting. The descriptor has the one `exports` directive that was written.

[Read more](../38-modules-and-packages/unit-38.md#exports-opens-and-services)

## Question 13

**Answer:** A, C, E

Objective: Working with Arrays and Collections

- **A.** The deque holds the elements in the order of the list.
- **B.** `poll()` takes from the front: 1.
- **C.** `poll` on an empty queue returns `null`. It is `remove()` that throws.
- **D.** `peek` on an empty queue returns `null` too. It is `element()` that throws.
- **E.** A priority queue hands out the smallest element first, whatever the order of insertion.

[Read more](../25-deques-and-wildcard-generics/unit-25.md)

## Question 14

**Answer:** A

Objective: Using Object-Oriented Concepts in Java

- **A.** The two keys are equal and have the same hash code, so the second `put` replaces the value and keeps the key object that was there. `Objects.equals` is true for two `null`s. `instanceof` is false for `null`, so `equals(null)` is false, as the contract demands.
- **B.** `equals` and `hashCode` both ignore case; the map sees one key.
- **C.** When the key is already present, a `HashMap` replaces the value only.
- **D.** The second `put` stores the value 2.
- **E.** The pattern test handles `null` without a dereference.

[Read more](../13-inheritance-and-polymorphism/unit-13.md)

## Question 15

**Answer:** B

Objective: Working with Streams and Lambda Expressions

- **A.** `prefix::concat` is bound to the object `prefix`: it computes `prefix.concat(argument)`.
- **B.** Four kinds of method reference: a constructor, a static method, a method of one particular object, and an instance method whose object is the first argument. `int[]::new` creates an array of the given length.
- **C.** `parse.apply("40")` is an `Integer`; adding 2 is arithmetic, not string concatenation.
- **D.** Indexes start at 0: `j`, `a`, `v`.
- **E.** An array constructor reference takes the length as its argument.

[Read more](../27-method-references/unit-27.md)

## Question 16

**Answer:** C

Objective: Working with Arrays and Collections

- **A.** `entrySet`, `keySet` and `values` are views of the map. Changes made through them change the map.
- **B.** Removing from the key view and from the value view removes entries.
- **C.** `setValue` on an entry writes into the map. Removing `a` from the key set removes its entry; `removeIf` on the values removes the entry with 30. A map from `Map.of` cannot be changed.
- **D.** `Map.of` returns an unmodifiable map; `put` throws even for a key that is there.
- **E.** `setValue` changes a value, not the structure of the map, and is allowed during iteration.

[Read more](../24-maps-and-generics/unit-24.md)

## Question 17

**Answer:** D

Objective: Controlling Program Flow

- **A.** The variable of a for-each loop is a copy of the element. Changing it does not change the array.
- **B.** The last test, 7 > 7, is false, but the decrement still happens: `k` ends as 6.
- **C.** After `continue`, the rest of the body is skipped; the incremented even elements are not added.
- **D.** The first loop changes nothing. The second adds the odd elements, 1 and 3, and increments the even ones to 3 and 5. The `while` loop runs for 10, 9 and 8, three times; the fourth test fails and leaves `k` at 6.
- **E.** The `while` body runs three times, not four.

[Read more](../07-loops-labels-and-assertions/unit-07.md)

## Question 18

**Answer:** E

Objective: Working with Arrays and Collections

- **A.** The rows of a two-dimensional array may differ in length; the second row was created with 2 elements.
- **B.** The fourth argument of `arraycopy` is the position in the target: 2.
- **C.** The second argument is the position in the source: copying starts with the element at index 1.
- **D.** The variable is an `Object[]`, but the array is a `String[]`, and it checks what is stored in it.
- **E.** `new int[2][]` creates two empty row slots, filled afterwards. `arraycopy` takes two elements from index 1 of the source to index 2 of the target. An array of strings refuses an `Integer` at run time with `ArrayStoreException`.

[Read more](../20-arrays/unit-20.md)

## Question 19

**Answer:** A, D, E

Objective: Using Object-Oriented Concepts in Java

- **A.** The object is a `Manager`, which implements `Payable`. The type of the variable does not matter.
- **B.** An `Intern` is `Staff`, but not `Payable`.
- **C.** `getClass()` gives the class of the object, `Manager`.
- **D.** Two references of different types to one object. A cast changes the type of the reference, never the object.
- **E.** `instanceof` is false for `null`.

[Read more](../16-casting-and-instanceof/unit-16.md)

## Question 20

**Answer:** C

Objective: Using Object-Oriented Concepts in Java

- **A.** `B` overrides `who()`, and `B` is more specific than `A`: the version of `B` is the one `D` inherits.
- **B.** `B.super.who()` calls the default method of `B`, which returns `B` followed by the result of `A`.
- **C.** `D` gets `who()` from `B` and from `A` by way of `C`; the one in `B` overrides the one in `A`, so there is no conflict. `X.super.who()` calls the default method of a direct superinterface. A static interface method is called on the interface.
- **D.** There would be a conflict if `C` declared its own default `who()`. It only passes on the one that `B` overrides.
- **E.** It is allowed in a default method of an interface that extends `A` directly.

[Read more](../14-abstract-classes-and-interfaces/unit-14.md)

## Question 21

**Answer:** C

Objective: Handling Exceptions

- **A.** `finally` runs after a `return` in the `try` block as well, so three times.
- **B.** The multi-catch names `IllegalStateException` as its second alternative.
- **C.** A custom checked exception must be declared and handled; the unchecked one need not be declared, and may be caught in the same multi-catch, since the two types are unrelated. `finally` runs on every way out.
- **D.** `e` refers to the exception object, whose class is `StockException`.
- **E.** They can. Only a type and its own subtype cannot.

[Read more](../18-exception-basics/unit-18.md)

## Question 22

**Answer:** A

Objective: Controlling Program Flow

- **A.** `continue` belongs to the loop: for 1 it jumps to the loop's condition and skips `append(i)`. `break` belongs to the switch: for 2 the number is appended. `case 3` falls through into `default`. 4 matches `default` only.
- **B.** `continue` skips the rest of the loop body, the `append(i)` included.
- **C.** `case 3` has no `break` and runs on into `default`.
- **D.** The loop body runs once more for `i` equal to 4, since the condition is tested after the body.
- **E.** It is allowed when the switch is inside a loop; it continues that loop.

[Read more](../07-loops-labels-and-assertions/unit-07.md)

## Question 23

**Answer:** A, B

Objective: Handling Date, Time, Text, Numeric and Boolean Values

- **A.** A `Duration` is an amount of seconds; a day here is exactly 24 hours.
- **B.** A `Period` has years, months and days. `ofWeeks(1)` is stored as 7 days.
- **C.** `equals` compares the three parts one by one: 12 months and 0 years are not 0 months and 1 year.
- **D.** A date is not before itself.
- **E.** A `LocalTime` wraps round: one minute before midnight is 23:59, the latest time of the day, not an earlier one.

[Read more](../31-date-time/unit-31.md)

## Question 24

**Answer:** E

Objective: Handling Date, Time, Text, Numeric and Boolean Values

- **A.** Both operands are numbers; `+` adds them.
- **B.** The `int` 5 is boxed to an `Integer`, and a `Long` is never equal to an `Integer`.
- **C.** `five` is an `Integer` object, so `remove(Object)` is chosen and removes the value 5, not the element at index 5.
- **D.** `Double.equals` tells 0.0 and -0.0 apart, although `==` on the primitives does not.
- **E.** `parseInt` gives an `int`, `valueOf` an `Integer` that is unboxed. `equals` of a wrapper is false for another wrapper type. `parseBoolean` ignores case.

[Read more](../03-strings-text-blocks-and-wrappers/unit-03.md)

## Question 25

**Answer:** A

Objective: Handling Date, Time, Text, Numeric and Boolean Values

- **A.** `floor` goes down to -1.0. `round` returns a `long`, 3. The absolute value of the smallest `int` does not fit and stays negative. `max` of an `int` and a `double` is a `double`. `pow` returns a `double`. `floorMod` has the sign of the divisor. The root of a negative number is `NaN`, not an exception.
- **B.** That is `Math.ceil(-0.5)`. `floor` gives the next lower whole number.
- **C.** `Math.round(double)` returns a `long`.
- **D.** 2147483648 is not an `int`; `Math.abs` returns the argument unchanged.
- **E.** -1 is the result of the `%` operator. `floorMod(-7, 3)` is 2.

[Read more](../05-math-stringbuilder-and-precedence/unit-05.md)

## Question 26

**Answer:** C

Objective: Managing Concurrent Code Execution

- **A.** `ConcurrentHashMap.merge` is atomic for a key, and a synchronized list lets one thread in at a time. Nothing is lost.
- **B.** `toList()` keeps the encounter order of the stream, in parallel too. Element 999 is 999.
- **C.** Both shared collections are safe for use by several threads, so the counts are exact. Only the order inside `shared` is not determined, and the program does not print it. Collecting with `toList()` is ordered.
- **D.** Neither collection is being iterated while it changes.
- **E.** The key is `true` for even numbers and `false` for odd ones: 500 each.

[Read more](../37-executors-and-synchronization/unit-37.md)

## Question 27

**Answer:** C

Objective: Using Java I/O API

- **A.** `walk` includes the starting folder itself as its first element.
- **B.** `walk` goes into all subfolders and lists folders as well as files: the root, `a`, `a/b`, and three files.
- **C.** `walk` gives the root and everything below it, six entries; with depth 1, the root and its two children. `find` keeps the two `.txt` files. `list` gives the direct children only, without the root. Deleting in reverse order removes files before their folders.
- **D.** `z.log` does not end in `.txt`.
- **E.** `list` does not include the folder that is listed.

[Read more](../33-paths-and-files/unit-33.md)

## Question 28

**Answer:** B

Objective: Packaging and Deploying Java Code

- **A.** `java.sql.Date` is in the module `java.sql`, not in `java.base`.
- **B.** One line with the modules that the code uses directly, separated by commas: `java.util` is in `java.base`, `java.sql.Date` in `java.sql`.
- **C.** The option prints module names, and `java.util` is a package.
- **D.** The modules that `java.sql` itself requires are left out; they follow from it.
- **E.** That is the form of the `-summary` option.

[Read more](../40-jars-and-runtime-images/unit-40.md#dependency-analysis-with-jdeps)

## Question 29

**Answer:** A, B, D

Objective: Using Java I/O API

- **A.** One is a folder, the other a file.
- **B.** `createFile` creates a file of zero bytes.
- **C.** `resolve` builds a path. It does not create a file.
- **D.** An empty file reads as an empty string and as a list without lines, not as `null`.
- **E.** A folder is not a regular file, and the file exists.

[Read more](../33-paths-and-files/unit-33.md)

## Question 30

**Answer:** B

Objective: Using Java I/O API

- **A.** A `BufferedWriter` keeps what it is given in its buffer. Nothing reaches the `StringWriter` before `flush()` or `close()`.
- **B.** The two characters arrive with `flush()`. `PrintWriter` has `printf` and `print` for every type. The scanner reads tokens separated by white space; `3.5` is not an `int`, and `hasNextInt()` says so without consuming it.
- **C.** `print` adds no space and no line break.
- **D.** `nextInt()` returns an `int`, and `number + 1` is 13.
- **E.** `hasNextInt()` only looks. It is `nextInt()` that would throw.

[Read more](../34-byte-and-character-io/unit-34.md)

## Question 31

**Answer:** E

Objective: Packaging and Deploying Java Code

- **A.** The file name is used only when the manifest gives no name.
- **B.** `Automatic-Module-Name` in the manifest takes precedence over the name derived from the file.
- **C.** The package name plays no part in the name of the module.
- **D.** A JAR without a descriptor on the module path is an automatic module, whatever its manifest says.
- **E.** The manifest entry names the module. It is still automatic: it has no descriptor. `report.app` has one and is an ordinary named module.

[Read more](../40-jars-and-runtime-images/unit-40.md#automatic-modules)

## Question 32

**Answer:** A, B

Objective: Managing Concurrent Code Execution

- **A.** A thread that was created and not started is `NEW`.
- **B.** Virtual threads are always daemon threads.
- **C.** `ofPlatform()` builds a platform thread.
- **D.** The static method `interrupted()` returns `true` and clears the flag, so the second test finds it `false`.
- **E.** A thread is alive between its start and its end. This one was never started.

[Read more](../36-threads-and-virtual-threads/unit-36.md)

## Question 33

**Answer:** B

Objective: Handling Date, Time, Text, Numeric and Boolean Values

- **A.** Integer division cuts off towards zero, giving -3, and the remainder has the sign of the left operand: -1.
- **B.** `5 & 3` is 1, and `1 | 8` is 9. `+` binds tighter than `<<`: 1 shifted by 4 is 16. `x` becomes 3 + 3 * 2, and `y` 4. The two arms of the conditional are `int` and `double`, so its type is `double`.
- **C.** The shift distance is `3 + 1`, since addition has the higher precedence.
- **D.** With an `int` and a `double` arm, the conditional expression is a `double`, whichever arm is taken.
- **E.** `y++` gives the old value 3 to the multiplication.

[Read more](../04-operators-casting-and-promotion/unit-04.md)

## Question 34

**Answer:** B, C

Objective: Handling Exceptions

- **A.** `Exception` is checked: the method must catch it or declare it.
- **B.** An unchecked exception needs no declaration.
- **C.** A method may declare a checked exception that it never throws.
- **D.** A checked exception may be caught only if the `try` block can throw it.
- **E.** `finally` does not handle anything. The exception leaves the method, which does not declare it.

[Read more](../18-exception-basics/unit-18.md)

## Question 35

**Answer:** B

Objective: Handling Exceptions

- **A.** A class whose initialization has failed is unusable for good.
- **B.** The first use of `Config` runs its static initializer, which throws; the JVM wraps that in an `ExceptionInInitializerError`. Every later use of the class throws `NoClassDefFoundError`.
- **C.** Initialization is tried once. Afterwards the error is a `NoClassDefFoundError`.
- **D.** An exception that leaves a static initializer arrives wrapped in an `ExceptionInInitializerError`.
- **E.** The compiler does not run the method. The field is simply not a compile-time constant.

[Read more](../10-static-members-and-initialization/unit-10.md)

## Question 36

**Answer:** A, C

Objective: Handling Date, Time, Text, Numeric and Boolean Values

- **A.** From index 1 up to, but not including, index 1: nothing.
- **B.** `split` drops empty strings at the end; the result is `a` and `b`.
- **C.** When one string is the beginning of the other, the shorter one is smaller.
- **D.** `trim()` creates a new string at run time; `==` compares references, and this is not the object from the pool.
- **E.** The result is `a-b`, three characters.

[Read more](../03-strings-text-blocks-and-wrappers/unit-03.md)

## Question 37

**Answer:** B

Objective: Using Object-Oriented Concepts in Java

- **A.** The lambda reads `counter[0]` when it runs, not when it was created.
- **B.** A local class and a lambda may use local variables that are effectively final. `prefix` and `counter` never change; the element inside the array does, and all three suppliers share that array. Records may be declared inside a method.
- **C.** The first and third supplier call `next()` on the same `Local` object, which counts on.
- **D.** It changes an element of the array. The variable `counter` itself is never assigned again.
- **E.** Local records are allowed.

[Read more](../15-object-lifecycle-nested-types-and-enums/unit-15.md)

## Question 38

**Answer:** C, E

Objective: Using Object-Oriented Concepts in Java

- **A.** Both methods accept no arguments, and neither parameter type is more specific than the other.
- **B.** With varargs in play, boxing is allowed too: the `int` fits both methods, and the call is ambiguous.
- **C.** An `int[]` is exactly the parameter of the first method and cannot be an `Integer[]`.
- **D.** Each argument can be boxed or unboxed to fit either method: ambiguous.
- **E.** An `Integer[]` matches the second method only.

[Read more](../09-methods-and-parameter-passing/unit-09.md)

## Question 39

**Answer:** D

Objective: Managing Concurrent Code Execution

- **A.** A virtual thread is always a daemon thread.
- **B.** A platform thread created from `main` inherits its daemon status, and `main` is not a daemon.
- **C.** `unstarted` builds the thread without starting it: its state is `NEW`.
- **D.** The builder creates a virtual thread that is not started. Virtual threads are daemons; the platform thread here is not. After `join()` the thread is terminated. A virtual thread has no name unless one is given: the empty string.
- **E.** `startVirtualThread` gives the thread no name.

[Read more](../36-threads-and-virtual-threads/unit-36.md)

## Question 40

**Answer:** B, C

Objective: Controlling Program Flow

- **A.** A switch expression must have a value for every input; for an `int` that takes a `default`.
- **B.** Complete, and both arms give an `int`.
- **C.** A switch statement over an `int` need not cover every value.
- **D.** For any other value of `n`, `d` has no value when it is printed.
- **E.** A final variable may be assigned once.

[Read more](../06-decisions-and-switch-expressions/unit-06.md)

## Question 41

**Answer:** B

Objective: Working with Arrays and Collections

- **A.** `sort(null)` sorts by natural order.
- **B.** After `removeIf` the list is 1, 3; after `replaceAll` 10, 30; then 20 is put in front. The list iterator replaces 10 by 15 and inserts 40 after 30, which is allowed through the iterator. Sorted: 15, 20, 30, 40.
- **C.** `iterator.set(15)` replaces the element that `next()` just returned.
- **D.** `iterator.add(40)` inserts into the list.
- **E.** That happens when the list is changed behind the iterator's back. Changes made through the iterator itself are safe.

[Read more](../21-lists-and-arraylist/unit-21.md)

## Question 42

**Answer:** A

Objective: Managing Concurrent Code Execution

- **A.** `getAndIncrement` returns the old value, `incrementAndGet` the new one. `compareAndSet` writes only if the present value is the expected one: it is 7, not 5. `updateAndGet` returns the result, `getAndAdd` the value before the addition.
- **B.** The method named `getAnd...` gets first: it returns 5.
- **C.** The value is 7 when 5 is expected, so the first `compareAndSet` changes nothing and returns `false`.
- **D.** `getAndAdd` returns the value it found, 20.
- **E.** The second `compareAndSet` succeeded and stored 10, which is then doubled.

[Read more](../37-executors-and-synchronization/unit-37.md)

## Question 43

**Answer:** E

Objective: Working with Streams and Lambda Expressions

- **A.** The downstream collector `filtering` lets only the items above 30 into the lists.
- **B.** `filtering` inside `groupingBy` keeps the group, with an empty list. A `filter` before the collector would have lost the key `usb`.
- **C.** The map of `partitioningBy` lists `false` first.
- **D.** Both keys are always present, and one item costs more than 60.
- **E.** Grouped by type into a sorted map; inside each group the cheap items are filtered out and the names collected. The group `usb` stays, empty. Three items are at most 60, one is above.

[Read more](../29-collectors-and-optional/unit-29.md)

## Question 44

**Answer:** C

Objective: Controlling Program Flow

- **A.** A stock of 2 is not 0 and is less than 3, so the middle branch of the chained conditional applies.
- **B.** 5 is not greater than 5.
- **C.** One label may list several constants. Conditionals chain from left to right: first `stock == 0`, then `stock < 3`. The `default` block yields the code in lower case, or `none`; but with a stock of 0 the result is `out` whatever the size.
- **D.** `default` yields `code.toLowerCase()`.
- **E.** The size is `none`, but the stock is 0, and the first test of the last line returns `out`.

[Read more](../06-decisions-and-switch-expressions/unit-06.md)

## Question 45

**Answer:** E

Objective: Using Object-Oriented Concepts in Java

- **A.** The superclass constructor runs before the body of the subclass constructor, not after.
- **B.** `Book(int)` has no explicit call, so the compiler inserts `super()`, which is `Product()`, and that one calls `Product(String)` with `none`.
- **C.** The name of the first book is set to `none` by the chain `Product()` to `Product(String)`.
- **D.** `new Book("Java")` calls `super(title)` directly: only `Product(String)` runs, printing one 2.
- **E.** `Book()` calls `Book(int)`, which starts with the inserted `super()`: `Product()` calls `Product(String)`, printing 2, then 1; then 4, then 3. The second object prints 2 and 5.

[Read more](../11-classes-and-constructors/unit-11.md)

## Question 46

**Answer:** D

Objective: Implementing Localization

- **A.** The first format is asked for in German, where the grouping sign is a dot.
- **B.** A percent format multiplies by 100.
- **C.** The German decimal sign is a comma.
- **D.** In a pattern, `0` is a digit that is always shown and `#` one that is shown when needed: `#,##0.00` gives grouping and two decimals, `000.#` three digits before the point and at most one after. 4.25 is rounded half to even, to 4.2.
- **E.** `0.00` forces two decimals, `000` forces three digits, and the rounding goes to the even neighbour.

[Read more](../32-formatting-locales-and-resources/unit-32.md)

## Question 47

**Answer:** A

Objective: Handling Exceptions

- **A.** Variables that are effectively final may be named in the `try` header. The body ends normally. `b` is closed first and throws: that becomes the main exception. `a` is closed next, and its exception is added as suppressed.
- **B.** Resources close in reverse order: the last one named is closed first.
- **C.** Every resource is closed, also after an earlier `close()` has thrown.
- **D.** The first exception thrown stays the main one, and that is the one from `b`.
- **E.** Since Java 9, an existing final or effectively final variable may be used.

[Read more](../19-try-with-resources/unit-19.md)

## Question 48

**Answer:** E

Objective: Using Object-Oriented Concepts in Java

- **A.** An override may make a method more accessible: protected to public.
- **B.** An override may return a subtype: `String` for `Object`.
- **C.** From package access to protected is more access, which is allowed.
- **D.** A static method may hide the static method of the superclass. It carries no `@Override`.
- **E.** An override may not reduce access. The method is protected in `Base`, and package access is less.

[Read more](../13-inheritance-and-polymorphism/unit-13.md)

## Question 49

**Answer:** B, E

Objective: Packaging and Deploying Java Code

- **A.** A plain requirement on an existing module.
- **B.** A module may be required once.
- **C.** A qualified export of an existing package. That the target module does not require `shop.web` is no error.
- **D.** Any package of the module may be opened, exported or not.
- **E.** A required module must be found when the descriptor is compiled, and there is none of that name.

[Read more](../38-modules-and-packages/unit-38.md#module-descriptor-mechanics)

## Question 50

**Answer:** C

Objective: Working with Streams and Lambda Expressions

- **A.** The comparison by value is reversed: the highest count comes first.
- **B.** `toMap` with two arguments throws `IllegalStateException` when a key comes twice.
- **C.** `groupingBy` with `counting` gives the number of each word. The entries are sorted by count, highest first, and by key for equal counts. Without a merge function, `toMap` rejects the repeated `kb`.
- **D.** `counting()` counts the elements of each group.
- **E.** The entries come out of a `HashMap`, but they are sorted before they are joined.

[Read more](../29-collectors-and-optional/unit-29.md)
