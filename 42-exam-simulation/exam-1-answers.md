[Index](../README.md) | [Unit 42](unit-42.md) | [Questions](exam-1.md)

# Mock Exam 1: Answers

Open this page only after the 120 minutes. Count one point for each question answered exactly as keyed; 34 points or more is a pass. Every key is confirmed by the course's verifier: the code of question 7 is the file `exam-1/Q07.java`, which states at its top what the compiler or the program must do. For each question you missed, read why your option is wrong, and follow the link to the section that teaches the rule.

## Question 1

**Answer:** C, D

Objective: Packaging and Deploying Java Code

- **A.** A module of the JDK may be required, transitively or not.
- **B.** One directive may name several implementations, separated by commas.
- **C.** A service may appear in one `provides` directive only; the third class belongs into the list of the first.
- **D.** The module has no such package, and a package without classes cannot be exported.
- **E.** A module may use a service that it also provides.

[Read more](../39-jpms-services-and-reflection/unit-39.md#what-makes-a-class-a-provider)

## Question 2

**Answer:** D

Objective: Handling Date, Time, Text, Numeric and Boolean Values

- **A.** The backslash at the end of a line removes the line break, so `Keyboard` and `black` are one line; and the first line keeps two spaces of indentation.
- **B.** `Keyboard \` and `black` are joined into one line by the backslash.
- **C.** The least indented line decides how much is stripped. That is `Keyboard`, so `KB-21` keeps two leading spaces and has 7 characters.
- **D.** The indentation of the least indented line, `Keyboard`, is stripped from all; the closing delimiter is further right and does not count for less. `KB-21` keeps two spaces. The backslash joins the next two lines into `Keyboard black`. The closing delimiter on its own line gives a final line break.
- **E.** The closing delimiter stands on a line of its own, so the text ends with a line break.

[Read more](../03-strings-text-blocks-and-wrappers/unit-03.md)

## Question 3

**Answer:** B, D

Objective: Handling Exceptions

- **A.** `EOFException` is a checked exception that `load` does not throw, so it may not be caught here; it is a sibling of `FileNotFoundException`, not a supertype.
- **B.** Two unrelated types. The checked one is thrown by `load`; an unchecked one may always be caught.
- **C.** A checked exception that the `try` block cannot throw may not be caught; and the `FileNotFoundException` would stay unhandled.
- **D.** `Exception` may always be caught, and it covers the `FileNotFoundException`.
- **E.** The clause itself is legal, but the checked `FileNotFoundException` is then neither caught nor declared by `run`.

[Read more](../18-exception-basics/unit-18.md)

## Question 4

**Answer:** C

Objective: Using Object-Oriented Concepts in Java

- **A.** An enum is initialized when it is first used, which is at `Size.valueOf`, after the hyphen is printed.
- **B.** Initializing the enum creates all its constants, in order, not only the one asked for.
- **C.** The hyphen comes first. The first use of `Size` creates both constants and runs the constructor twice. `LARGE` has a body, so it is an object of an anonymous subclass: its `boxes()` is 3 * 2, and its class is not `Size.class`. Ordinals start at 0.
- **D.** `LARGE` overrides `boxes()` in its constant body.
- **E.** `ordinal()` counts from 0: `SMALL` is 0, `LARGE` is 1.

[Read more](../15-object-lifecycle-nested-types-and-enums/unit-15.md)

## Question 5

**Answer:** E

Objective: Handling Date, Time, Text, Numeric and Boolean Values

- **A.** 2025 has no 29 February; `plusYears` moves to the last valid day of the same month, 28 February.
- **B.** `LocalDate` is immutable. `date.plusDays(1)` returns a new date, which is thrown away.
- **C.** The period runs from the later date back to the earlier one, so it is negative.
- **D.** From 28 February 2025 back to 29 February 2024 is less than a full year: eleven months and thirty days. The years part is 0.
- **E.** `plusYears` adjusts to 28 February; `date` itself never changes; the period back is negative and shorter than a year.

[Read more](../31-date-time/unit-31.md)

## Question 6

**Answer:** A, C

Objective: Using Object-Oriented Concepts in Java

- **A.** With `&&`, the right side runs only if the pattern matched, so `n` is in scope there and in the statement.
- **B.** With `||`, the right side runs when the pattern did not match, and then there is no `n`.
- **C.** The two permitted types are both covered, so the switch is exhaustive without `default`.
- **D.** The first label takes every `Result`; the second is dominated.
- **E.** The component of `Ok` is an `int`; a record pattern cannot take it as a `String`.

[Read more](../17-records-sealed-and-patterns/unit-17.md)

## Question 7

**Answer:** C

Objective: Packaging and Deploying Java Code

- **A.** `shop.app` does not read `shop.tax`.
- **B.** `shop.pricing` requires `shop.model` transitively, so `shop.app` reads it too.
- **C.** The requirement on `shop.tax` is not transitive. `shop.app` reads `shop.pricing` and, through it, `shop.model`, but not `shop.tax`.
- **D.** Only the non-transitive one is a problem.
- **E.** That is allowed; it is the case `requires transitive` was made for.

[Read more](../38-modules-and-packages/unit-38.md#transitive-dependencies)

## Question 8

**Answer:** E

Objective: Using Java I/O API

- **A.** The constructor of a serializable class does not run when an object is read, so no second `I`, and `count` is not set to 4.
- **B.** `Base` is not serializable: its fields are not written, and its constructor runs again on reading, which prints `B` and sets `label` to `base`.
- **C.** A transient field is not written, and since the constructor and initializers of `Item` do not run on reading, it has the default 0.
- **D.** A static field belongs to the class and is not part of any object's data. It has whatever value the class holds now: 2.
- **E.** Writing stores `sku` only. Reading runs the constructor of the first superclass that is not serializable, `Base`, and no constructor of `Item`: `B`, label `base`, `count` 0. The static field was never stored.

[Read more](../35-serialization/unit-35.md)

## Question 9

**Answer:** A, D

Objective: Working with Streams and Lambda Expressions

- **A.** The first argument becomes the object the method is called on, the second its parameter: `x.compareTo(y)` returns an `int`.
- **B.** `length()` takes no parameter, so there is no use for the second argument.
- **C.** A predicate must return a `boolean`, and `length()` returns an `int`.
- **D.** A static method with one `String` parameter that returns an `int`, which is boxed.
- **E.** A supplier has no argument, and an instance method named through its class needs an object to be called on.

[Read more](../27-method-references/unit-27.md)

## Question 10

**Answer:** B, C

Objective: Working with Streams and Lambda Expressions

- **A.** A lambda may read a local variable of the method only if that variable is never changed; here the lambda itself changes it.
- **B.** Neither variable is assigned again. Calling `add` changes the list object, not the variable `seen`.
- **C.** `f` is the lambda's own local variable and may change; `factor` is only read.
- **D.** The later assignment means `factor` is not effectively final, so the lambda may not use it.
- **E.** A lambda may not assign to a local variable of the enclosing method.

[Read more](../26-functional-interfaces-and-lambdas/unit-26.md)

## Question 11

**Answer:** E

Objective: Using Object-Oriented Concepts in Java

- **A.** The set looks in the bucket for the hash of `sale`, and the object sits in the bucket for the hash of `new`.
- **B.** Even the same object is not found: the search starts from its present hash code.
- **C.** The bucket for `new` is found, but the object there now has the name `sale` and is not equal.
- **D.** Nothing was removed. The object is still in the set, only unreachable by lookup.
- **E.** The object was stored under the hash code of `new`. After the change, a lookup with `sale` searches another bucket, and a lookup with `new` finds the bucket but no equal object.

[Read more](../13-inheritance-and-polymorphism/unit-13.md)

## Question 12

**Answer:** A, C, E

Objective: Working with Arrays and Collections

- **A.** Whatever the unknown type is, it is a `Number`.
- **B.** The list could be a `List<Double>`; the compiler cannot let an `Integer` in. Nothing but `null` can be added through `? extends`.
- **C.** The list holds `Integer` or a supertype of it, so an `Integer` always fits.
- **D.** The list could be a `List<Number>` or a `List<Object>`; what comes out is only known to be an `Object`.
- **E.** Reading from `? super` gives `Object`.

[Read more](../25-deques-and-wildcard-generics/unit-25.md)

## Question 13

**Answer:** A

Objective: Using Object-Oriented Concepts in Java

- **A.** The compiler tries widening first, then boxing, then varargs. A `short` and an `int` widen to `long`. An `Integer` matches exactly. No argument matches only the varargs method.
- **B.** For the `int` 4, widening to `long` is preferred to boxing to `Integer`.
- **C.** Varargs is the last resort; a `short` widens to `long`.
- **D.** A `short` cannot be boxed to `Integer`, and widening wins in any case.
- **E.** The three phases are tried in order, and the first that finds a method decides.

[Read more](../09-methods-and-parameter-passing/unit-09.md)

## Question 14

**Answer:** B

Objective: Controlling Program Flow

- **A.** Rows 1 and 2 both count before they reach the diagonal.
- **B.** Row 0 stops at once, since column 0 equals the row. Row 1 counts column 0, row 2 counts columns 0 and 1. In row 3, column 0 is not on the diagonal, and `break outer` ends everything.
- **C.** Row 3 counts nothing: `break outer` comes before `count++`.
- **D.** `break outer` leaves both loops when row 3 begins, so its three columns are not counted.
- **E.** `continue outer` abandons the rest of a row, it does not skip one cell only.

[Read more](../07-loops-labels-and-assertions/unit-07.md)

## Question 15

**Answer:** B

Objective: Handling Exceptions

- **A.** Resources are closed in the reverse of the order in which they were opened: `b` first.
- **B.** The body prints `T` and throws `X`. The resources close in reverse order, `B` then `A`, before the `catch` runs. Their exceptions are added to `X` as suppressed, in that order. `finally` comes last.
- **C.** The resources are closed before the `catch` block is entered.
- **D.** The exception from the body stays the main one. Exceptions from `close()` do not replace it; they are attached to it.
- **E.** `getSuppressed()` returns the two exceptions thrown by `close()`.

[Read more](../19-try-with-resources/unit-19.md)

## Question 16

**Answer:** A, C, D

Objective: Using Java I/O API

- **A.** `data/..` cancels out and `.` is dropped.
- **B.** Resolving an absolute path gives that absolute path: `/logs`.
- **C.** From `/data/a`, one step up and then `b/c`.
- **D.** The parent of `data/app.txt` is `data`, and its last name is `data`.
- **E.** A relative path has no root. `startsWith` compares whole names from the beginning, and the first name is `data`.

[Read more](../33-paths-and-files/unit-33.md)

## Question 17

**Answer:** C

Objective: Working with Arrays and Collections

- **A.** `putIfAbsent` treats a key with a `null` value as absent and stores the 5. And `compute` returns `null` for 5, which removes the entry.
- **B.** `compute` gets 5, and 5 > 4, so the function returns `null`: the mapping for `KB` is removed.
- **C.** `MS` gets 5, since its value was `null`. `merge` makes `KB` 2 + 3 and stores 3 for the new key `HD`. `computeIfPresent` does nothing for a missing key. `compute` returns `null` and removes `KB`.
- **D.** `computeIfPresent` does not call the function when the key is missing, and adds nothing.
- **E.** For a missing key, `merge` stores the given value and does not call the function.

[Read more](../24-maps-and-generics/unit-24.md)

## Question 18

**Answer:** A

Objective: Managing Concurrent Code Execution

- **A.** The iterator of a `CopyOnWriteArrayList` walks the array as it was when the loop began: two elements, while the additions go to a new copy. An `ArrayList` notices the change at the next step of its iterator, after one element was added. `merge` adds up.
- **B.** An `ArrayList` that is changed during a for-each loop over it throws `ConcurrentModificationException`, with one thread as with several.
- **C.** The additions to the `CopyOnWriteArrayList` are made; only the running iterator does not see them.
- **D.** The first `add` on the `ArrayList` succeeded. The exception comes from the iterator afterwards.
- **E.** That loop iterates over a snapshot with two elements.

[Read more](../37-executors-and-synchronization/unit-37.md)

## Question 19

**Answer:** C, D

Objective: Controlling Program Flow

- **A.** `null` cannot be the value of a primitive.
- **B.** The `int` constant 10 cannot be boxed to `Long`; boxing goes to `Integer` only.
- **C.** Each arm must be assignable to the target: 10 boxes to `Integer`, `20L` to `Long`, both are `Number`s, and `null` fits any reference type.
- **D.** As for `Number`: every arm is assignable to `Object`.
- **E.** `20L` is a `long` and cannot become an `Integer`.

[Read more](../06-decisions-and-switch-expressions/unit-06.md)

## Question 20

**Answer:** D

Objective: Using Object-Oriented Concepts in Java

- **A.** The compact constructor reassigns the parameter `sku`, and the fields are set from the parameters when it ends.
- **B.** Records compare by the values of their components, and both have `X` and 1.
- **C.** It may. What it may not do is assign to the fields, as in `this.sku = ...`.
- **D.** The second constructor calls the canonical one, whose compact form strips the text; then the fields are assigned. `equals` of a record compares the components.
- **E.** A record may declare more constructors, as long as each calls another one with `this(...)` in its first statement.

[Read more](../17-records-sealed-and-patterns/unit-17.md)

## Question 21

**Answer:** B

Objective: Managing Concurrent Code Execution

- **A.** A task that throws does not give `null`; `get()` throws.
- **B.** `get()` reports a failed task with an `ExecutionException` whose cause is the task's own exception. The `Future` of a `Runnable` gives `null`. After `shutdown()`, tasks already handed in still finish, and `isShutdown()` is true.
- **C.** The task's exception is not thrown as it is; it arrives wrapped in an `ExecutionException`, which is caught here.
- **D.** `shutdown()` refuses new tasks only. `plain` was submitted before.
- **E.** The task runs on the executor's thread. Its exception is stored in the `Future`.

[Read more](../37-executors-and-synchronization/unit-37.md)

## Question 22

**Answer:** A

Objective: Using Object-Oriented Concepts in Java

- **A.** The constructor of `Base` runs first and calls `print()`, which is the overriding method of `Derived`. The field initializer `value = 7` has not run yet, so the field still has its default, 0. The second call prints 7.
- **B.** The call inside the constructor is polymorphic too: the object is a `Derived`.
- **C.** Field initializers of a subclass run after the superclass constructor has returned.
- **D.** `print()` is called twice: once from the constructor, once from `main`.
- **E.** `value` is an `int`; it is 0 before its initializer runs, never `null`.

[Read more](../11-classes-and-constructors/unit-11.md)

## Question 23

**Answer:** A, E

Objective: Implementing Localization

- **A.** For `fr_CA` the search tries `Store_fr_CA`, then `Store_fr`, which exists and has the key.
- **B.** A key that the French bundle lacks is looked up in its parent, the base bundle.
- **C.** The bundle that was found is the one for `fr`; that is its locale.
- **D.** Nothing exists for German or for the default locale `en_US`, but the base bundle is the last candidate, so a bundle is found.
- **E.** `bye` comes from the base bundle, and the key set includes the parent's keys: `hello`, `tax`, `bye`.

[Read more](../32-formatting-locales-and-resources/unit-32.md)

## Question 24

**Answer:** D

Objective: Using Object-Oriented Concepts in Java

- **A.** The three names are three variables: the parameter is 1, `this.stock` is 3, `Q24.this.stock` is 5.
- **B.** The anonymous class overrides `text()`.
- **C.** An anonymous class has no name; its simple name is the empty string.
- **D.** 1 + 3 + 5. The object is of an anonymous subclass of `Label`, whose method returns `sale` and whose simple name is empty.
- **E.** That is how an inner class object is created from outside an instance method: it needs its outer object.

[Read more](../15-object-lifecycle-nested-types-and-enums/unit-15.md)

## Question 25

**Answer:** A, C

Objective: Implementing Localization

- **A.** Grouping with commas, a decimal point, and no padding with zeros.
- **B.** The percent format shows no decimals unless told to: the result is `26%`.
- **C.** In German the grouping sign is a dot and the decimal sign a comma; `.2` gives two decimals.
- **D.** For a German format the dot is a grouping sign: the text is read as 15.
- **E.** Four letters `M` give the full month name: `March 9`. Three give `Mar`.

[Read more](../32-formatting-locales-and-resources/unit-32.md)

## Question 26

**Answer:** A

Objective: Handling Exceptions

- **A.** An overriding method may not add checked exceptions: it may declare the same ones, subclasses of them, or fewer. `StockException` is not an `IOException`.
- **B.** Extending `Exception` makes a checked exception, which is legal.
- **C.** That would happen if `StockException` extended `IOException`.
- **D.** The code does not compile; and if it did, the `IOException` would be caught and wrapped.
- **E.** `main` may declare any exception.

[Read more](../18-exception-basics/unit-18.md)

## Question 27

**Answer:** A

Objective: Packaging and Deploying Java Code

- **A.** The package is exported to `shop.app` only, so the question "exported to everybody" is answered with `false`. It is opened to `shop.mapper` only, so `shop.app` may use the public class but may not make a private field accessible.
- **B.** A qualified export is not an export to all modules.
- **C.** The package is opened to `shop.mapper`, not to `shop.app`.
- **D.** Being exported allows the use of public members only. Access to a private field by reflection needs `opens`.
- **E.** It can, and to different modules.

[Read more](../38-modules-and-packages/unit-38.md#exports-opens-and-services)

## Question 28

**Answer:** A

Objective: Working with Streams and Lambda Expressions

- **A.** The two orders with the id `A` are merged with `Integer::sum` to 400. The `TreeMap` puts `A` first. 400 is greater than 300, so the guarded label matches.
- **B.** 400 > 300 holds, so the first label is taken, not `default`.
- **C.** The map is a `TreeMap`; its first entry has the smallest key, `A`.
- **D.** A map has one entry for each key; the merge function combined the two values for `A`.
- **E.** That happens with the two-argument `toMap`. Here a merge function is given.

[Read more](../29-collectors-and-optional/unit-29.md)

## Question 29

**Answer:** D

Objective: Using Object-Oriented Concepts in Java

- **A.** The nested class `Counter` is initialized when it is first used, not when `Q29` starts.
- **B.** Static initialization happens once for the class, not once for each object.
- **C.** Instance initializers run before the body of the constructor.
- **D.** `m` first. The first `new Counter()` initializes the class: static field, then static block, in the order written. Then for each object: field initializer, instance block, constructor body.
- **E.** Initializers run in the order in which they are written: the static field is before the static block, and the instance field before the instance block.

[Read more](../10-static-members-and-initialization/unit-10.md)

## Question 30

**Answer:** B

Objective: Using Object-Oriented Concepts in Java

- **A.** `Order` copies the list in its constructor, so the later `add` does not reach it.
- **B.** `Order` holds its own unmodifiable copy: one line, and `add` throws. `Basket` holds the caller's list and sees the second line. A record's fields are final, but that does not make the objects they refer to immutable.
- **C.** `Basket` stores the reference it was given, and that list grew.
- **D.** `List.copyOf` returns an unmodifiable list; `add` on it throws `UnsupportedOperationException`.
- **E.** The copy protects `Order` against the change and against `add`.

[Read more](../12-access-control-and-encapsulation/unit-12.md)

## Question 31

**Answer:** D

Objective: Working with Streams and Lambda Expressions

- **A.** The downstream collector maps each word to its first letter in upper case before collecting.
- **B.** The map is a `TreeMap`, sorted by key: 3 before 4.
- **C.** The letters are collected into a set, which keeps one `A`.
- **D.** Grouped by length into a sorted map; in each group the first letters are collected into a sorted set, without duplicates.
- **E.** There is a form with classifier, map factory and downstream collector.

[Read more](../29-collectors-and-optional/unit-29.md)

## Question 32

**Answer:** A

Objective: Handling Date, Time, Text, Numeric and Boolean Values

- **A.** Boxing reuses `Integer` objects from -128 to 127, so `a == b`; 128 gives two objects. `Math.round` rounds a tie towards positive infinity: -2. `7 / 2` is integer division, 3, then 3 * 2.0. `'a' + 1` is a constant that fits a `char`.
- **B.** 128 is outside the range of cached `Integer` objects, and `==` compares references.
- **C.** `Math.round(-2.5)` is -2: ties go up, towards positive infinity.
- **D.** `7 / 2` has two `int` operands and is 3 before the multiplication with a `double`.
- **E.** `next` is a `char`, and a `char` is printed as a character.

[Read more](../03-strings-text-blocks-and-wrappers/unit-03.md)

## Question 33

**Answer:** B, D

Objective: Handling Date, Time, Text, Numeric and Boolean Values

- **A.** `null` alone has no type from which `var` could infer one.
- **B.** The array creation expression has the type `int[]`.
- **C.** An array initializer without `new int[]` needs the declared type to say what it is, and `var` gives none.
- **D.** The cast gives the expression the type `String`.
- **E.** `var` needs its initializer in the declaration.

[Read more](../08-scope-and-var/unit-08.md)

## Question 34

**Answer:** E

Objective: Working with Streams and Lambda Expressions

- **A.** `partitioningBy` always has both keys, also when one group is empty.
- **B.** The map of `partitioningBy` shows `false` before `true`.
- **C.** The average of no numbers is an empty `OptionalDouble`, and `orElse` supplies -1.
- **D.** The three-argument `reduce` adds each word's length to the sum: 2 + 5 + 2.
- **E.** The reduction changes type, from words to an `int`, which needs the form with a combiner. Both partitions exist, `false` first. An empty stream has no average.

[Read more](../30-advanced-streams-and-parallel-processing/unit-30.md)

## Question 35

**Answer:** E

Objective: Working with Arrays and Collections

- **A.** A `TreeSet` decides everything with its comparator. Two strings of the same length compare as 0 and count as the same element.
- **B.** `BB` has the length of `AA` and is not added.
- **C.** When an equal element is already there, `add` keeps the old one and returns `false`.
- **D.** `contains` uses the comparator too: any string of length 2, and any of length 1, is found.
- **E.** Sorted by length. `BB` is rejected as a duplicate of `AA`. `contains("DD")` and `contains("c")` are true, because the comparator finds an element of the same length.

[Read more](../23-sets-queues-and-ordering/unit-23.md)

## Question 36

**Answer:** C

Objective: Controlling Program Flow

- **A.** A `case` with a colon falls through into the next one until a `break`.
- **B.** `case 7` has no `break`, so `default` runs after it.
- **C.** 100 enters at `case 10` and runs to the `break` after `B`. 85 enters at `case 8`. 71 enters at `case 7` and falls into `default`. 20 matches only `default`.
- **D.** The `break` after `text += "B"` ends the switch.
- **E.** `default` catches every value that no `case` names.

[Read more](../06-decisions-and-switch-expressions/unit-06.md)

## Question 37

**Answer:** B

Objective: Working with Streams and Lambda Expressions

- **A.** Intermediate operations do nothing until a terminal operation runs. `A` is printed before any element moves.
- **B.** Nothing happens before `count()`. Then `sorted` must see all elements, and hands them on in order; `limit(2)` lets two through, so `peek` prints 1 and 2.
- **C.** The size after `limit` cannot be known without running the pipeline, because of `distinct`, so `peek` does run.
- **D.** `limit(2)` stops asking after the second element; the 3 never reaches `peek`.
- **E.** `limit` is called on the stream once; that is one pipeline, built in two statements.

[Read more](../28-stream-pipelines/unit-28.md)

## Question 38

**Answer:** A

Objective: Working with Arrays and Collections

- **A.** `push` adds at the front, `add` and `offerLast` at the end: the deque is 1, 2, 3, 4. `removeLast` takes 4, `pop` takes 1 from the front, `peek` looks at 2 without removing it, `pollLast` takes 3.
- **B.** `push` puts the 1 in front of the 2, so `pop` returns 1.
- **C.** `add` appends at the end, so the last element is 4.
- **D.** `peek` does not remove the element it returns.
- **E.** `pop` removed the 1; the next element at the front is 2.

[Read more](../25-deques-and-wildcard-generics/unit-25.md)

## Question 39

**Answer:** C

Objective: Handling Date, Time, Text, Numeric and Boolean Values

- **A.** The right-hand side is 24, not 12: `x++` yields 4, the value before the increment, and 4 + 2 is 6.
- **B.** That is the right-hand side alone. The compound assignment adds it to the old value of `x`.
- **C.** `x += e` reads `x` first and keeps the 1. Then `(x = 4)` is 4, `(x++ + 2)` is 6, the product is 24, and 1 + 24 is stored. The increment inside is overwritten.
- **D.** That would use the 5 that `x` holds after `x++` as the left operand, but the left operand was read before the right side ran.
- **E.** `var` infers `int`, and every operation here is legal for an `int`.

[Read more](../04-operators-casting-and-promotion/unit-04.md)

## Question 40

**Answer:** B, C

Objective: Managing Concurrent Code Execution

- **A.** `volatile` makes each read and each write visible to other threads. `count++` is a read, an addition and a write, and two threads can still read the same value.
- **B.** Both threads lock the same object, so only one of them is inside `increment()` at a time.
- **C.** `incrementAndGet()` does the three steps as one indivisible operation.
- **D.** Every call locks a new object of its own. Nobody ever waits, so nothing is protected.
- **E.** An array element is an ordinary variable. Declaring the array reference `final` protects nothing inside it.

[Read more](../37-executors-and-synchronization/unit-37.md)

## Question 41

**Answer:** D

Objective: Managing Concurrent Code Execution

- **A.** `invokeAll` returns the futures in the order of the tasks, not in the order in which they finish.
- **B.** This executor starts a new virtual thread for every task.
- **C.** Leaving the `try` block calls `close()`, which shuts the executor down and waits until its tasks have ended.
- **D.** The futures come back in task order. Each task runs on a virtual thread. `close()` has terminated the executor. The main thread is a platform thread.
- **E.** `main` runs on a platform thread, whatever executors it creates.

[Read more](../36-threads-and-virtual-threads/unit-36.md)

## Question 42

**Answer:** C

Objective: Working with Streams and Lambda Expressions

- **A.** The blank string does not pass the filter, so the optional is empty at that point.
- **B.** Nothing is trimmed; the filter removes the value, and `or` supplies another.
- **C.** `filter` empties the optional. `or` replaces an empty optional with the supplied one, `fallback`, of length 8. `map` on an empty optional stays empty, and `orElse` gives -1.
- **D.** `map` is not applied to an empty optional; the result is empty.
- **E.** `orElseThrow()` is called on an optional that holds 8.

[Read more](../29-collectors-and-optional/unit-29.md)

## Question 43

**Answer:** A, C, E

Objective: Using Object-Oriented Concepts in Java

- **A.** An interface may have private methods with a body, for use by its default methods.
- **B.** Interface methods are public or private, never protected.
- **C.** A static method with a body is allowed.
- **D.** `default` is for instance methods; it cannot be combined with `static`.
- **E.** Private static methods are allowed.

[Read more](../14-abstract-classes-and-interfaces/unit-14.md)

## Question 44

**Answer:** B

Objective: Using Java I/O API

- **A.** `normalize` removes `.` and also a name together with the `..` that follows it: `orders/..` disappears.
- **B.** A path is a list of names: five as given, `.` and `..` counted. Normalized, it is `archive/x.txt`. `resolveSibling` replaces the last name. No root, so it is relative. None of this looks at the disk.
- **C.** `Path.of` does not tidy up; the two special names are elements like any other.
- **D.** `resolveSibling("y.txt")` gives `archive/y.txt`.
- **E.** These are operations on names. Nothing is read from the file system.

[Read more](../33-paths-and-files/unit-33.md)

## Question 45

**Answer:** B

Objective: Handling Date, Time, Text, Numeric and Boolean Values

- **A.** `c += "op"` runs when the program runs and creates a new `String` object, which is not the one from the pool.
- **B.** `"sh" + "op"` is a constant expression, joined by the compiler, so `b` is the pooled `"shop"`. `c` is built at run time and is another object. `intern()` returns the pooled one.
- **C.** Two literals joined by `+` are a compile-time constant and share the pool entry with `a`.
- **D.** `intern()` returns the object from the pool, which is the one `a` refers to.
- **E.** Both `b` and `d` refer to the pooled string.

[Read more](../03-strings-text-blocks-and-wrappers/unit-03.md)

## Question 46

**Answer:** E

Objective: Controlling Program Flow

- **A.** The code does not compile, so nothing is printed.
- **B.** That would be the output if the `String` label were removed; as written, the compiler rejects it.
- **C.** `case null` would handle it, if the code compiled.
- **D.** `case null` is legal in a pattern switch, and so is a separate `default`.
- **E.** Every `String` is a `CharSequence`, so the earlier label takes them all: the later one is dominated, with or without its guard. The two `Integer` labels are in the right order, the guarded one first.

[Read more](../17-records-sealed-and-patterns/unit-17.md)

## Question 47

**Answer:** E

Objective: Packaging and Deploying Java Code

- **A.** The JAR on the module path is an automatic module, and its name is derived from the file name: `stock.tools`.
- **B.** The name comes from the file name of the JAR, not from the package inside.
- **C.** The version at the end of the file name is cut off.
- **D.** An automatic module exports all its packages and reads all other modules.
- **E.** The file name without `.jar` and without the version, with the hyphen turned into a dot. Automatic modules export everything and read everything.

[Read more](../40-jars-and-runtime-images/unit-40.md#automatic-modules)

## Question 48

**Answer:** D

Objective: Working with Arrays and Collections

- **A.** `remove(1)` with an `int` removes the element at index 1, which is the 2, not the value 1.
- **B.** `remove(1)` takes the index 1, and `remove(Integer.valueOf(3))` then removes the value 3.
- **C.** The second call has an `Integer` argument and removes the value 3.
- **D.** `remove(int)` removes by index: the 2 goes. `remove(Object)` removes by value: the 3 goes. Removing a value that is not there returns `false` and changes nothing.
- **E.** `Integer.valueOf(7)` selects `remove(Object)`, which looks for the value 7 and does not use it as an index.

[Read more](../21-lists-and-arraylist/unit-21.md)

## Question 49

**Answer:** C

Objective: Handling Exceptions

- **A.** The value to return was fixed when `return value` was evaluated. Changing the variable in `finally` comes too late.
- **B.** A `return` in `finally` discards the exception that was on its way.
- **C.** `read` returns the 1 it had already evaluated. In `write`, the `return` in `finally` replaces the exception.
- **D.** Neither: the returned value is 1, and the exception is lost.
- **E.** It may. The compiler only warns.

[Read more](../18-exception-basics/unit-18.md)

## Question 50

**Answer:** B

Objective: Using Object-Oriented Concepts in Java

- **A.** Methods are chosen by the object's class at run time: `value.label()` runs the method of `Child`.
- **B.** A field is chosen by the declared type of the expression: `value.label` is the field of `Parent`. The method call is polymorphic and returns the field of `Child`. After the cast, the field of `Child` is read.
- **C.** Fields are not overridden. Through a `Parent` variable, the field of `Parent` is read.
- **D.** The cast changes the type of the expression to `Child`, so the field of `Child` is read.
- **E.** Hiding a field is legal.

[Read more](../13-inheritance-and-polymorphism/unit-13.md)
