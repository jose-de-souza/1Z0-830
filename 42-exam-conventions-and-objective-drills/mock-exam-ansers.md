# Mock Exam Answer Guide - Questions 1-50

**Warning:** Do not open this guide before finishing the full 120-minute timed simulation in [unit-42.md](unit-42.md) under real exam conditions, on paper, in one sitting. Use this guide only afterward, to understand gaps in questions you missed or guessed on. Never consult AI, notes, or any guide during a real timed attempt, and never use AI, search engines, notes, or any outside material during the actual Oracle exam. Never paste, reproduce, or share real Oracle exam questions anywhere, in this repository or elsewhere; this guide only explains the original practice questions in unit-42.md.

## Question 1

**Correct answer:** C

**A.** `13` is incorrect. This value would only appear if the right-hand side were evaluated before `x`'s original value was captured, or if the increment were applied before the multiplication. Java captures the left operand's value for a compound assignment before evaluating the right-hand side, so the trace does not reach `13`.

**B.** `24` is incorrect. `24` is the value of the right-hand side expression `(x = 4) * (x++ + 2)` alone: `x = 4` sets `x` to `4` and yields `4`; `x++` then yields `4` (post-increment, so it uses the value before incrementing) and leaves `x` at `5`; `4 + 2` is `6`; `4 * 6` is `24`. This is only the right operand's value, not the final result of the `+=`, which still adds the saved original value of `x`.

**C.** `25` is correct. `x += (x = 4) * (x++ + 2)` behaves as `x = x + ((x = 4) * (x++ + 2))`, where the first `x` is read and saved (`1`) before the right-hand side runs. The right-hand side evaluates left to right: `(x = 4)` sets `x` to `4` and yields `4`; `(x++ + 2)` reads the current `x` (`4`) for the postfix result, increments `x` to `5`, then adds `2` to make `6`; the product is `4 * 6 = 24`. The compound assignment then computes `1 + 24 = 25` and stores `25` into `x`, overwriting the `5` left by the increment. [Read more](../04-operators-casting-and-promotion/unit-04.md#exam-level-combinations)

**D.** `29` is incorrect. `29` would follow only if the saved left-hand value were `5` instead of `1`, for example by re-reading `x` after the assignment inside the right-hand side rather than using the value captured before the right-hand side began evaluating. Compound assignment reads and saves the left operand exactly once, before the right-hand side runs.

**E.** The code compiles. `var x = 1;` infers `int`. Every subassignment (`x = 4`) and increment (`x++`) applies to the same `int` variable, and the compound assignment's implicit cast back to `int` never loses information here, so there is no compile-time error.

## Question 2

**Correct answer:** B and D

**A.** `var first = null;` does not compile. `var` infers its type from the initializer's compile-time type, and the `null` literal has no type that `var` can adopt on its own; the compiler cannot pick a useful reference type from a bare `null`.

**B.** `var second = new int[] {1, 2};` compiles. The initializer is a complete array-creation expression with a well-defined compile-time type, `int[]`, so `var` infers `int[]` directly. [Read more](../07-scope-and-var/unit-07.md#local-inference)

**C.** `var third = {1, 2};` does not compile. An array initializer shorthand (`{1, 2}` without `new` and an element type) is only legal when the declared type is already a known array type; `var` supplies no such type, so this bare initializer has no compile-time type to infer.

**D.** `var fourth = (String) null;` compiles. The cast `(String) null` gives the expression a compile-time type of `String`, even though its runtime value is `null`, so `var` infers `String`. [Read more](../07-scope-and-var/unit-07.md#local-inference)

**E.** `var fifth; fifth = 5;` does not compile. `var` requires an initializer in the same declaration statement; it cannot be declared first and assigned on a later line, unlike an ordinary typed local variable.

## Question 3

**Correct answer:** B

**A.** `true:true:true` is incorrect. It would require `a == c` to be `true`, but `c` is built by runtime concatenation (`c += "op"` on a non-final variable), which produces a new `String` object distinct from the interned literal `"shop"`.

**B.** `true:false:true` is correct. `b` is formed by concatenating two compile-time constant literals (`"sh" + "op"`), so the compiler folds it into the same interned literal as `a`, making `a == b` `true`. `c` starts as `"sh"` and is mutated with `c += "op"` at runtime; because `c` is a variable, not a constant expression, this concatenation creates a new `String` object that is equal in content but not the same reference as the pooled literal, making `a == c` `false`. `d` is `c.intern()`, which returns the canonical pooled instance for `"shop"`, the same instance as the literal `a`, making `a == d` `true`. [Read more](../03-strings-text-blocks-and-wrappers/unit-03.md#strings-and-text-blocks)

**C.** `false:false:true` is incorrect. It would require `a == b` to be `false`, but concatenating two literal operands is a compile-time constant expression, so `b` is interned identically to `a` and `a == b` is `true`.

**D.** `true:false:false` is incorrect. It would require `a == d` to be `false`, but `intern()` always returns the pool's canonical reference for equal content, so `d` is reference-equal to the literal `a`.

**E.** The code does not throw an exception. Every operation used (`+`, `+=`, `intern()`, `==`) is well-defined for these non-null `String` values, so execution completes and prints normally.

## Question 4

**Correct answer:** C and D

**A.** `long` does not allow the code to compile. The `default -> null;` arm requires the switch expression's target type to accept a `null` result, but `long` is a primitive type and a `null` reference cannot be assigned or converted to a primitive, so this arm fails regardless of the other arms.

**B.** `Long` does not allow the code to compile. The `case 1 -> 10;` arm supplies an `int` constant. Reaching a `Long` target from an `int` value would require a widening primitive conversion to `long` followed by a boxing conversion to `Long`, but assignment contexts do not permit combining a widening primitive conversion with a boxing conversion in that order, so this arm does not convert.

**C.** `Number` allows the code to compile. Each arm reaches `Number` through a boxing conversion optionally followed by a widening reference conversion: `10` boxes to `Integer` and widens to `Number`; `20L` boxes to `Long` and widens to `Number`; `null` is directly assignable to any reference type, including `Number`. [Read more](../08-methods-and-parameter-passing/unit-08.md#boundary-and-failure-cases)

**D.** `Object` allows the code to compile, for the same reason as `Number`: `10` boxes to `Integer` and widens to `Object`; `20L` boxes to `Long` and widens to `Object`; `null` is assignable to any reference type. [Read more](../08-methods-and-parameter-passing/unit-08.md#boundary-and-failure-cases)

**E.** `Integer` does not allow the code to compile. `case 2 -> 20L;` supplies a `long` value. Reaching an `Integer` target would require narrowing `long` to `int` before boxing, but narrowing primitive conversions are not part of assignment conversion here (the constant-narrowing special case applies only to `byte`, `short`, and `char` targets, not `Integer`), so this arm does not convert.

## Question 5

**Correct answer:** B

**A.** "It always prints `10`" is incorrect. The `finally` block always runs after the `try` block completes, and its `if` condition inspects `probe.length`, which is always `0` for `new int[0]`, so the reassignment to `20` always executes.

**B.** "It always prints `20`" is correct. `n = 10;` in the `try` block cannot throw, so `n` is definitely assigned by the time the `finally` block runs. `probe` is `new int[0]`, so `probe.length` is always exactly `0`, and `0 >= 0` is always `true` at runtime, so the `finally` block always reassigns `n` to `20` before `println` runs. [Read more](../16-exception-basics/unit-16.md#finally-and-completion)

**C.** "It may print `10` or `20`" is incorrect. The condition in `finally` is not data-dependent or racy here; `probe.length` is deterministically `0` on every execution, so the branch that sets `n = 20` is taken every single time, not merely sometimes.

**D.** The code does compile. `n` is definitely assigned by the unconditional `n = 10;` in the `try` block before control reaches the `println`, and the compiler does not need to prove the `finally` block's `if` condition is true to accept this program; definite assignment from the `try` block alone is sufficient here.

**E.** The code does not throw `IllegalStateException`. No statement in `run()` constructs or throws that exception, and array length access, comparisons, and assignments here cannot raise it.

## Question 6

**Correct answer:** A, B, C, and D

**A.** `price(s);` compiles. In the first (strict) overload-resolution phase, `short` widens directly to `long` through a widening primitive conversion, making `price(long)` applicable; `price(int...)` is only considered as a fixed-arity `int[]` parameter in this phase, and a `short` does not match `int[]`, so `price(long)` is chosen without ambiguity. [Read more](../08-methods-and-parameter-passing/unit-08.md#declarations-and-invocation)

**B.** `price(4);` compiles. The `int` literal `4` widens to `long` in the strict phase, making `price(long)` applicable; `price(Integer)` would require boxing, which the strict phase does not allow, and `price(int...)` again only matches an actual `int[]` argument in this phase, so `price(long)` is selected. [Read more](../08-methods-and-parameter-passing/unit-08.md#declarations-and-invocation)

**C.** `price(Integer.valueOf(4));` compiles. The argument's compile-time type is already `Integer`, which is an exact match for `price(Integer)` by identity conversion in the strict phase; `price(long)` cannot accept an `Integer` without unboxing, which the strict phase excludes, so `price(Integer)` is the only strict-phase match and is selected. [Read more](../08-methods-and-parameter-passing/unit-08.md#declarations-and-invocation)

**D.** `price();` compiles. No fixed-arity overload accepts zero arguments, so the strict and loose phases find nothing applicable; the final varargs phase accepts an empty argument list for `price(int...)`, so that method is invoked with a zero-length array. [Read more](../08-methods-and-parameter-passing/unit-08.md#declarations-and-invocation)

**E.** "Exactly one call compiles" is incorrect and is not itself a call. All four calls in A through D compile, each resolving to a specific overload through the phased resolution rules, so the premise that only one compiles is false.

## Question 7

**Correct answer:** B

**A.** `PP` is incorrect. It would require `value.label()` to return `Parent`'s field, but method calls dispatch dynamically to the actual object's overriding method, which is `Child.label()` here, not `Parent.label()`.

**B.** `PC` is correct. Field access is resolved statically using the reference's declared type, so `value.label` reads `Parent`'s field, `"P"`, regardless of the actual object. Method calls are dispatched dynamically based on the runtime type, so `value.label()` invokes `Child.label()`, which returns `Child`'s own field `label`, `"C"` (the unqualified `label` inside `Child.label()` resolves to `Child`'s field, since fields are not overridden or hidden by declared-type lookup the way methods are dispatched). Concatenating gives `"P" + "C"`, which is `"PC"`. [Read more](../12-inheritance-and-polymorphism/unit-12.md#overriding-and-dispatch)

**C.** `CP` is incorrect. It would require the field access to use the runtime type (as if fields were polymorphic like methods) while the method call somehow used the declared type; both effects are reversed from how Java actually resolves each construct.

**D.** `CC` is incorrect. It would require `value.label` to also dispatch dynamically to `Child`'s field, but field access does not participate in dynamic dispatch; only overridden instance methods do.

**E.** The code does not throw `NullPointerException`. Both `label` fields are initialized with string literals during construction, and `value` is a valid `Child` instance, so there is no null reference involved in this expression.

## Question 8

**Correct answer:** A, C, and E

**A.** `interface A { private void x() {} }` compiles independently. Since Java 9, an interface may declare a private instance method as long as it has a body, and this one does; private interface methods are legal helper methods not exposed to implementers. [Read more](../13-abstract-classes-and-interfaces/unit-13.md#interface-mechanics)

**B.** `interface B { protected void x(); }` does not compile. An interface method without a body is implicitly `public abstract`; `protected` is not a legal modifier for an interface method, whether abstract or otherwise, so this declaration is rejected.

**C.** `interface C { static void x() {} }` compiles independently. A static interface method is implicitly public, must have a body, belongs to the interface itself, and is not inherited by implementing classes; this declaration satisfies all of those rules. [Read more](../13-abstract-classes-and-interfaces/unit-13.md#interface-mechanics)

**D.** `interface D { default static void x() {} }` does not compile. `default` and `static` are mutually exclusive modifiers for an interface method; a method cannot simultaneously be an inherited instance default and a non-inherited static interface member.

**E.** `interface E { private static void x() {} }` compiles independently. Since Java 9, an interface may declare a private static method with a body, used to share implementation code between static and default methods without exposing it to implementers. [Read more](../13-abstract-classes-and-interfaces/unit-13.md#interface-mechanics)

## Question 9

**Correct answer:** B

**A.** "It prints ` X `" is incorrect. That would be the result only if the compact constructor's reassignment of `sku` were ignored; the compact constructor explicitly strips the parameter before the canonical fields are set, so the stored value is trimmed, not the original padded text.

**B.** "It prints `X`" is correct. `new Item(" X ")` calls the non-canonical constructor `Item(String sku)`, which delegates with `this(sku, 1)` to the canonical constructor using `count = 1`. The compact constructor body then runs, reassigning the parameter with `sku = sku.strip()`, turning `" X "` into `"X"`; since `count` is `1`, the validation `if (count < 1)` does not throw. Java assigns the (now-stripped) parameters to the record's fields after the compact constructor body finishes, so `sku()` returns `"X"`. [Read more](../15-records-sealed-and-patterns/unit-15.md#record-mechanics)

**C.** The code does compile. A compact constructor is permitted to reassign its component parameters (such as `sku = sku.strip()`); it is only direct field assignment, such as `this.sku = ...`, that is disallowed inside a compact constructor body.

**D.** The code does compile. A record may declare additional, non-canonical constructors as long as each one's first statement delegates to another constructor with `this(...)`, exactly as `Item(String sku)` does here by calling `this(sku, 1)`.

**E.** The code does not throw `IllegalArgumentException`. The validation check is `if (count < 1)`, and the effective `count` here is `1`, which is not less than `1`, so the compact constructor completes without throwing.

## Question 10

**Correct answer:** A and C

**A.** `if (r instanceof Ok(int n) && n > 0) System.out.println(n);` compiles. The record pattern `Ok(int n)` both tests that `r` is an `Ok` and deconstructs its component into `n`. Because `&&` only evaluates its right operand when the left operand (the pattern test) is `true`, the compiler can prove `n` is definitely assigned wherever it is used on the right of `&&` and inside the `if` body, so both `n > 0` and the `println(n)` compile. [Read more](../12-inheritance-and-polymorphism/unit-12.md#references-casts-and-patterns)

**B.** `if (r instanceof Ok(int n) || n > 0) System.out.println(n);` does not compile. With `||`, the right operand runs only when the left operand is `false`, meaning the pattern did *not* match; the compiler cannot prove `n` is assigned in that case, so `n` is not definitely assigned for `n > 0`, and this usage is rejected.

**C.** `var text = switch (r) { case Ok(int n) -> "" + n; case Problem p -> "bad"; };` compiles. `Result` is `sealed` and permits only `Ok` and `Problem`; this switch expression's case labels cover both permitted subtypes exactly, one with a record pattern that deconstructs `Ok`'s component and one with a simple type pattern for `Problem`, so the switch is exhaustive without needing a `default` label. [Read more](../15-records-sealed-and-patterns/unit-15.md#pattern-switch-mechanics)

**D.** `var text = switch (r) { case Result x -> "any"; case Ok o -> "ok"; };` does not compile. The first case, `case Result x`, is a type pattern for the sealed interface type itself, which matches every possible value of `r`, including every `Ok`; this makes the first case totally dominate the later, more specific `case Ok o`, and a dominated case label is a compile-time error.

**E.** "A `default` label is mandatory for every switch over a sealed type" is incorrect, and it is not a code statement to compile in the first place. A switch over a sealed type can be exhaustive, and therefore skip `default`, once its case labels cover every permitted direct subtype (or, for record types, every possible deconstruction), exactly as option C does.

## Question 11

**Correct answer:** B

**A.** `B7` is incorrect. It would require `Base`'s constructor to call `Base.print()` directly, but `print()` is an overridden instance method, and dynamic dispatch always selects the actual runtime class's override, `Derived.print()`, even when the call originates inside the superclass constructor.

**B.** `07` is correct. `new Derived()` first runs `Base()`, which calls `print()`. Dynamic dispatch sends this call to `Derived.print()`, but `Derived`'s instance initializer `value = 7` has not run yet at this point in construction (superclass construction completes before subclass field initializers), so `value` still holds its default `int` value, `0`, and `print()` prints `0`. Once `Base()` returns, `Derived`'s field initializer runs and sets `value` to `7`. The explicit `new Derived().print()` statement then calls `print()` again, this time after full construction, printing `7`. The two prints concatenate to `07`. [Read more](../12-inheritance-and-polymorphism/unit-12.md#boundary-and-failure-cases)

**C.** `77` is incorrect. It would require `value` to already be `7` during the superclass constructor's call to `print()`, but that call happens before `Derived`'s own instance initializers execute, so the first print necessarily observes the default `0`, not `7`.

**D.** `0B7` is incorrect. It would require `Base.print()` to run in addition to `Derived.print()` during construction, but only one `print()` call happens inside the constructor, and dynamic dispatch routes it to `Derived.print()`, not `Base.print()`, so no `B` is ever printed.

**E.** The code does not throw `NullPointerException`. `value` is an `int` field with a default value of `0`, not a reference type, so there is no null dereference anywhere in this trace; every `print()` call reads a defined `int` value.

## Question 12

**Correct answer:** A and D

**A.** "Equal objects must have equal hash codes" is correct. This is the first half of the `hashCode` contract: whenever `equals` reports two objects as equal, `hashCode` must return the same value for both, or hash-based lookups such as `HashMap.get` and `HashSet.contains` could fail to find a stored equal key. [Read more](../20-collections-overview/unit-20.md#equality-and-hashing)

**B.** "Unequal objects must have unequal hash codes" is incorrect. The contract only requires equal objects to share a hash code; it explicitly permits unequal objects to collide on the same hash code. Hash-based collections are built to tolerate such collisions by falling back to `equals` within a bucket.

**C.** "Overriding `hashCode` alone changes `Object.equals` to value equality" is incorrect. `Object.equals` performs reference equality unless a class also overrides `equals` itself. Overriding only `hashCode` changes how the object's hash bucket is computed but does not alter what `equals` considers equal, which can leave the two methods contract-inconsistent.

**D.** "A mutable field used by both methods can make a key unreachable in a `HashMap` after mutation" is correct. If a key object's field participates in `hashCode` and `equals` and is mutated after insertion, later lookups recompute a different bucket (or fail the `equals` check within the original bucket), so `get` and `remove` can no longer locate the entry even though the object instance is still stored in the map. [Read more](../20-collections-overview/unit-20.md#mutable-keys-and-elements)

**E.** "`TreeSet` always calls `hashCode` before comparing elements" is incorrect. `TreeSet` orders and tests uniqueness purely through `Comparable.compareTo` or a supplied `Comparator`; it never calls `hashCode`, unlike `HashSet`, which relies on `hashCode` to select a bucket before confirming with `equals`.

## Question 13

**Correct answer:** B

**A.** `2:2` is incorrect. It would require `b`'s mutation to also affect `a`, as if `clone()` on an `int[]` produced a second reference to the same storage rather than an independent copy of the element values.

**B.** `2:9` is correct. `int[].clone()` produces a new array object with its own copy of the primitive element values, so `b` is independent storage from `a` after the clone. Mutating `b[1]` to `9` leaves `a` unchanged at `{1, 2, 3}`, while `b` becomes `{1, 9, 3}`. `values[0]` is `a`, so `((int[]) values[0])[1]` reads `2`; `values[1]` is `b`, so `((int[]) values[1])[1]` reads `9`, printing `2:9`. [Read more](../18-arrays/unit-18.md#copying-and-ranges)

**C.** `9:9` is incorrect. It would require `a` to share storage with `b`, but `clone()` on an array always allocates a new array object; primitive elements are copied by value into that new array, so changes through `b` cannot be observed through `a`.

**D.** The code does not throw `ClassCastException`. Both elements of the `Object[]` array are genuinely `int[]` references (`a` and `b` are each assigned into an `Object[]` and then cast back to `int[]`), so each cast succeeds against the object's actual runtime type.

**E.** The code does compile. `clone()` is available on every array type and returns a type compatible with the array's own type here (assignable to `int[]` without an explicit cast on the declaration), `Object[] values = {a, b};` is a valid array initializer holding two `int[]` references as `Object`, and casting each element back to `int[]` before indexing is valid array-access syntax.

## Question 14

**Correct answer:** A, C, and E

**A.** `Number n = source.get(0);` compiles. `source` is `List<? extends Number>`, so every element it can produce is guaranteed to be at least a `Number`; reading through an upper-bounded wildcard always yields a value safely assignable to the bound type. [Read more](../37-deques-and-wildcard-generics/unit-37.md#upper-bounded-wildcards)

**B.** `source.add(3);` does not compile. An upper-bounded wildcard list is a producer only: the compiler cannot prove the unknown captured type accepts an `int`/`Integer` argument (the actual list could be `List<Double>`), so no non-null value can be added through a `List<? extends Number>` reference.

**C.** `target.add(3);` compiles. `target` is `List<? super Integer>`, so every possible captured type is `Integer` or one of its supertypes, meaning any of them can legally hold an `Integer`; writing an `int` (auto-boxed to `Integer`) through a lower-bounded wildcard is exactly the safe direction for that wildcard. [Read more](../37-deques-and-wildcard-generics/unit-37.md#lower-bounded-wildcards)

**D.** `Integer i = target.get(0);` does not compile. Reading from a `List<? super Integer>` only guarantees an `Object` back, because the captured type could be `Number`, `Object`, or any other supertype of `Integer`; the compiler cannot narrow that read to `Integer` without an explicit cast.

**E.** `Object o = target.get(0);` compiles. Every element retrieved from any `List<? super Integer>` is at least an `Object`, which is the one guaranteed common supertype across all possible captured types for a lower-bounded wildcard, so assigning the read result to `Object` is always safe. [Read more](../37-deques-and-wildcard-generics/unit-37.md#lower-bounded-wildcards)

## Question 15

**Correct answer:** A

**A.** "It prints `[1]`" is correct. `values.remove(1)` passes a primitive `int`, so overload resolution selects `remove(int index)`, removing the element at index `1` (the value `2`), leaving `[1, 3]`. `values.remove(Integer.valueOf(3))` passes an `Integer` object, so overload resolution selects `remove(Object o)`, removing the first element equal to `3` by value, leaving `[1]`. [Read more](../19-lists-and-arraylist/unit-19.md#the-remove-overloads)

**B.** "It prints `[2]`" is incorrect. It would require the first `remove(1)` to remove the value `1` itself (as if it matched by value), but an `int` argument binds to `remove(int index)`, which removes by position, taking out the element at index `1` (value `2`), not the value `1`.

**C.** "It prints `[1, 2]`" is incorrect. It would require the second call, `remove(Integer.valueOf(3))`, to have no effect, but boxing the argument to `Integer` selects the value-based `remove(Object)` overload, which does find and remove the matching value `3`.

**D.** The code does not throw `IndexOutOfBoundsException`. After the first removal the list is `[1, 3]`, which has two elements at valid indexes `0` and `1`; the second call removes by object value using a valid, present value, so no index is ever accessed out of bounds.

**E.** The code does not fail to compile due to ambiguous overloads. `remove(int)` and `remove(Object)` have different formal parameter types, and each call site supplies an argument of a compile-time type, `int` or `Integer`, that exactly matches one overload without requiring boxing or widening for both simultaneously, so resolution is unambiguous at each call site.

## Question 16

**Correct answer:** A, B, and E

**A.** `set.size()` is `2` is guaranteed. The comparator orders solely by `String.length()`. `"AA"` (length `2`) is added first. `"BB"` (also length `2`) compares equal to `"AA"` under this comparator, so `TreeSet.add` treats it as a duplicate position and does not add it. `"C"` (length `1`) compares as strictly less than the stored length-two entry and is added, leaving exactly two elements. [Read more](../21-sets-queues-and-ordering/unit-21.md#sorted-set-duplicate-rules)

**B.** `set.contains("DD")` is `true` is guaranteed. `TreeSet.contains` uses the comparator, not `equals`, to test membership. `"DD"` has length `2`, which compares as equal to the stored length-two element (`"AA"`) under this length-based comparator, so `contains` reports `true` even though `"DD"` was never added and is not `equals` to `"AA"`. [Read more](../21-sets-queues-and-ordering/unit-21.md#sorted-set-duplicate-rules)

**C.** "Iteration order starts with a two-character string" is incorrect. The surviving elements are `"AA"` (length `2`) and `"C"` (length `1`), and a `TreeSet` iterates in ascending comparator order; sorting by length ascending places `"C"` first, so iteration starts with the one-character string, not a two-character one.

**D.** `set.equals(Set.of("AA", "BB", "C"))` is `true` is incorrect. `Set.of("AA", "BB", "C")` contains three distinct elements, because `"AA"`, `"BB"`, and `"C"` are pairwise unequal under `String.equals`. The `TreeSet` here contains only two elements (`"BB"` was rejected as a duplicate position), and `Set.equals` requires both sets to have the same size and content, so sets of size `2` and `3` can never be equal.

**E.** "The comparator is inconsistent with `String.equals`" is guaranteed. The comparator returns `0` for `"AA"` and `"BB"`, treating them as equivalent positions, even though `"AA".equals("BB")` is `false`; a comparator whose zero-result cases do not align with `equals` is, by definition, inconsistent with equals, which is exactly what causes `"BB"` to be silently dropped here. [Read more](../21-sets-queues-and-ordering/unit-21.md#inconsistent-comparators)

## Question 17

**Correct answer:** B

**A.** `1:2:3` is incorrect. It would require `removeLast()` to remove from the front and `pop()`/`peek()` to act on the back, but `ArrayDeque` used as a `Deque` keeps `push`/`pop`/`peek` at the front and `removeLast`/`offerLast` at the back consistently, not reversed.

**B.** `3:1:2` is correct. `offerFirst(2)` makes the deque `[2]`. `push(1)` is equivalent to `addFirst(1)`, making it `[1, 2]`. `offerLast(3)` appends at the tail, making it `[1, 2, 3]`. `removeLast()` removes and returns the tail element, `3`, leaving `[1, 2]`. `pop()` is equivalent to `removeFirst()`, removing and returning `1`, leaving `[2]`. `peek()` is equivalent to `peekFirst()`, returning `2` without removing it. Concatenating gives `3:1:2`. [Read more](../21-sets-queues-and-ordering/unit-21.md#double-ended-queues)

**C.** `3:2:1` is incorrect. It would require `pop()` to return the same element `peek()` later returns without either call actually removing that shared element, but `pop()` does remove the front element (`1`), so a later `peek()` sees the next element (`2`), not the value `pop()` already removed.

**D.** `2:1:3` is incorrect. It would require `removeLast()` to return the front element instead of the tail element, but `removeLast()` operates strictly on the tail end of the deque, which holds `3` at that point, not `2`.

**E.** The code does not throw `NoSuchElementException`. Each removal or peek operation, `removeLast()`, `pop()`, and `peek()`, is called only while the deque still holds enough elements to satisfy it, so none of them run against an empty deque.

## Question 18

**Correct answer:** A and D

**A.** `computeIfAbsent` can invoke its function when the key is present with a `null` value. Its specification treats a key mapped to `null` the same as an absent key: if the current value is `null`, the mapping function still runs to attempt to compute a replacement value. [Read more](../22-maps-and-generics/unit-22.md#compute-methods)

**B.** `computeIfPresent` does not invoke its function when the key's current value is `null`. It only runs its remapping function when the key is present with a non-null value; a key mapped to `null` is treated as if no usable current value exists, so the function is skipped.

**C.** `putIfAbsent` does not invoke any function; it takes a plain replacement value, not a function. It installs that value when the key is absent or currently mapped to `null`, but there is no supplied lambda to run in either case.

**D.** `replaceAll` can invoke its function when the key is present with a `null` value. `replaceAll` applies its `BiFunction` to every entry currently in the map, regardless of whether an entry's current value happens to be `null`, and stores each computed replacement. [Read more](../22-maps-and-generics/unit-22.md#conditional-updates)

**E.** `getOrDefault` does not invoke any function; it takes a plain default value, not a function, and simply returns the default when the key is absent, without special-casing a key that is present but mapped to `null`.

## Question 19

**Correct answer:** C

**A.** "It prints `a2`" is incorrect. It would require `iterator.remove()` to succeed and shrink the list to size `2`, but `List.of(...)` returns an immutable list whose iterator does not support removal at all.

**B.** "It prints `a3`" is incorrect. It would require `iterator.remove()` to be silently ignored while leaving the original size intact, but `remove()` on this iterator does not silently no-op; it throws before any size is printed.

**C.** "It prints `a`, then throws `UnsupportedOperationException`" is correct. `iterator.next()` returns `"a"`, which is printed first. `List.of(...)` produces an unmodifiable list, and its iterator's `remove()` method is not supported; calling it throws `UnsupportedOperationException` before `list.size()` is ever reached, so no further output is printed. [Read more](../20-collections-overview/unit-20.md#unsupported-operations)

**D.** "It throws before printing anything" is incorrect. `iterator.next()` runs and its result is printed successfully before `iterator.remove()` is even called, so `"a"` is printed before the exception occurs.

**E.** The code does not fail to compile. `List.of("a", "b", "c")` returns a `List<String>`, `iterator()` and `next()` and `remove()` are all valid `Iterator<String>` operations to call syntactically, and `list.size()` is a valid `List` method; the failure here is a runtime `UnsupportedOperationException`, not a compilation error.

## Question 20

**Correct answer:** A, C, D, and E

**A.** `Check<String> a = String::isBlank;` compiles. `Check<T>` has the shape `T -> boolean`. `String::isBlank` is an unbound instance method reference: the first (and only) functional parameter becomes the receiver, so it behaves like `value -> value.isBlank()`, which returns `boolean` exactly as `Check.test` requires. [Read more](../24-method-references/unit-24.md#unbound-instance-references)

**B.** `Check<String> b = value -> value.length();` does not compile. `Check<T>`'s abstract method returns `boolean`, but `value.length()` returns `int`; a lambda body's expression type must be compatible with the functional interface's return type, and `int` is not assignable to `boolean` without an explicit, nonexistent conversion, so this lambda does not match `Check`'s shape.

**C.** `Predicate<String> c = String::isEmpty;` compiles. `Predicate<T>`'s shape is `T -> boolean`, and `String::isEmpty` is an unbound instance reference equivalent to `value -> value.isEmpty()`, which returns `boolean`, matching `Predicate.test` exactly. [Read more](../23-functional-interfaces-and-lambdas/unit-23.md#four-core-shapes)

**D.** `Supplier<String> d = String::new;` compiles. `Supplier<T>`'s shape is `() -> T`. `String::new` is a constructor reference; the no-argument `String()` constructor matches the zero-parameter shape of `Supplier.get`, and its constructed type, `String`, matches the type argument. [Read more](../24-method-references/unit-24.md#constructor-references)

**E.** `Function<String, Integer> e = String::length;` compiles. `Function<T, R>`'s shape is `T -> R`. `String::length` is an unbound instance reference equivalent to `value -> value.length()`, returning `int`, which is boxed to `Integer` to match the target type `Function<String, Integer>`. [Read more](../24-method-references/unit-24.md#unbound-instance-references)

## Question 21

**Correct answer:** A

**A.** `8` is correct. The lambda `x -> x * factor` captures the local variable `factor`, which is effectively final because it is assigned exactly once (`int factor = 2;`) and, as shown, is never reassigned afterward (the later assignment is commented out). `op.applyAsInt(4)` computes `4 * factor` using the captured value `2`, giving `8`. [Read more](../23-functional-interfaces-and-lambdas/unit-23.md#effective-finality)

**B.** `12` is incorrect. It would require the lambda to observe a later value of `factor`, such as `3` from the commented-out reassignment, producing `4 * 3`. As written, that reassignment never executes, so the captured value of `factor` never changes from `2`.

**C.** "The shown code does not compile because captured locals are never allowed" is incorrect. Lambdas may capture effectively final local variables from their enclosing scope; capture is only rejected when the captured local is not effectively final. `factor` is effectively final in the code as shown, so the capture is legal.

**D.** "It compiles as shown; uncommenting the assignment has no effect on compilation" is incorrect. Uncommenting `factor = 3;` reassigns `factor` after it is already captured by the lambda, which removes its effective finality. That reassignment would then produce a compile-time error at the lambda's capture of `factor`, not a program that still compiles unaffected.

**E.** "Uncommenting the assignment changes the output to `12`" is incorrect. It assumes the program still compiles and only its runtime output changes. Uncommenting the reassignment instead removes `factor`'s effective finality and causes a compile-time error, so the program would never run and produce any output at all.

## Question 22

**Correct answer:** A and D

**A.** `String::compareTo` is correct. `String.compareTo(String)` is an instance method taking one `String` parameter and returning `int`. As an unbound instance reference targeting `BiFunction<String, String, Integer>`, the first functional parameter supplies the receiver and the second supplies `compareTo`'s argument, so it behaves like `(s1, s2) -> s1.compareTo(s2)`, whose `int` result boxes to `Integer`. [Read more](../24-method-references/unit-24.md#receiver-adds-a-parameter)

**B.** `String::length` is incorrect. `length()` takes no parameters, so an unbound reference to it only consumes the first functional parameter as the receiver and has no method parameter to receive the second functional parameter; its arity does not match the two-parameter shape `BiFunction` requires.

**C.** `Integer::parseInt` is incorrect. `parseInt(String)` takes only one parameter, and `parseInt(String, int)` expects an `int` radix as its second parameter, not a `String`; neither overload accepts two `String` arguments the way `BiFunction<String, String, Integer>` supplies them.

**D.** `String::indexOf` is correct. `indexOf(String)` is an instance method taking one `String` parameter and returning `int`. As an unbound instance reference, the first functional parameter supplies the receiver and the second supplies `indexOf`'s argument, behaving like `(s1, s2) -> s1.indexOf(s2)`, whose `int` result boxes to `Integer`. [Read more](../24-method-references/unit-24.md#receiver-adds-a-parameter)

**E.** `StringBuilder::new` is incorrect. As a constructor reference, no functional parameter is consumed as a receiver; all functional parameters would need to match a single `StringBuilder` constructor's parameters directly. No `StringBuilder` constructor accepts two `String` arguments, and its constructed type is `StringBuilder`, not `Integer`, so it cannot implement this `BiFunction` on either count.

## Question 23

**Correct answer:** B

**A.** `12A:2` is incorrect. It would require the `peek` output to appear before `"A"` is printed, but `System.out.print("A")` runs as an ordinary statement immediately after the stream is assigned, before the terminal operation `count()` triggers any traversal or `peek` output.

**B.** `A12:2` is correct. `System.out.print("A")` runs first, printing `A`. `stream.limit(2).count()` is the pipeline's only terminal operation, so it now triggers execution. `distinct()` removes the duplicate `1` from `3, 1, 2, 1`, leaving `3, 1, 2`; because `distinct` can change the element count, the stream loses its known size, so `count()` cannot shortcut past this stage and must actually traverse elements through `peek`. `sorted()` must buffer all of `3, 1, 2` before it can emit anything, producing ascending order `1, 2, 3`. Downstream, `limit(2)` and `count()` pull elements one at a time: the first pulled element, `1`, passes through `peek` and prints `1`; the second, `2`, passes through `peek` and prints `2`, satisfying `limit(2)`'s quota, so `3` is never pulled. `count` reports `2`. The final print statement then prints `:2`. Concatenating gives `A12:2`. [Read more](../25-stream-pipelines/unit-25.md#exam-level-combinations)

**C.** `A:2` is incorrect. It would require `count()` to compute its result directly from the source size, skipping `peek` entirely, but `distinct()` removes the stream's known size, so this size-based shortcut does not apply here, and `peek` runs for each element that is actually pulled through the pipeline.

**D.** `A123:2` is incorrect. It would require all three surviving elements, `1`, `2`, and `3`, to pass through `peek`, but `limit(2)` is short-circuiting: once two elements have been accepted downstream, no further elements are pulled from `sorted`, so `3` never reaches `peek`.

**E.** "The stream has already been consumed before `count()`" is incorrect. Building the pipeline with `distinct()`, `sorted()`, and `peek()` only creates lazy intermediate stages; no terminal operation runs until `stream.limit(2).count()`, which is the first and only terminal operation invoked on `stream`.

## Question 24

**Correct answer:** A and C

**A.** `reduce(0, Integer::sum)` is correct. `0` is the neutral identity for addition, and integer addition is associative, so regrouping the operands across sequential or parallel partitions cannot change the total. [Read more](../38-advanced-streams-and-parallel-processing/unit-38.md#reduction-laws)

**B.** `reduce(1, (a, b) -> a - b)` is incorrect. Subtraction is not associative: `(a - b) - c` does not generally equal `a - (b - c)`, so splitting the stream into different parallel partitions and recombining subtraction results can produce different totals depending on how the work was divided.

**C.** `reduce(1, (a, b) -> a * b)` is correct. `1` is the neutral identity for multiplication, and multiplication over positive integers is associative, so regrouping the operands across sequential or parallel partitions produces the same product. [Read more](../38-advanced-streams-and-parallel-processing/unit-38.md#reduction-laws)

**D.** `reduce("", (a, b) -> a + b, (a, b) -> b + a)` after mapping to strings is incorrect. The three-argument `reduce` requires the combiner to be compatible with the accumulator so that combining partial results agrees with what the accumulator alone would have produced. Here the accumulator concatenates in order `a + b` while the combiner reverses it to `b + a`; a sequential stream never calls the combiner and produces one ordering, while a parallel stream calls the combiner to merge partial results and can produce a different ordering, so the two are not guaranteed to match.

**E.** "`findAny()` always returns the first element" is incorrect. `findAny()` is intentionally free to return any encountered element, particularly to allow a parallel stream to return as soon as any thread finds a match without waiting to establish encounter order; only `findFirst()` guarantees the first element.

## Question 25

**Correct answer:** B

**A.** `Map<Integer, List<String>>` containing lowercase strings is incorrect. The downstream collector `Collectors.mapping(String::toUpperCase, Collectors.toSet())` both uppercases each element and collects into a `Set`, not a `List`, and it does not leave the strings in their original lowercase form.

**B.** `Map<Integer, Set<String>>` containing uppercase strings is correct. `groupingBy(String::length, ...)` classifies by `String.length()`, an `int` that boxes to the `Integer` key type: `"ant"` and `"cat"` both have length `3`, and `"bear"` has length `4`. The downstream `mapping(String::toUpperCase, Collectors.toSet())` transforms each grouped string to uppercase before collecting the group's values into a `Set<String>`, producing `{3=[ANT, CAT], 4=[BEAR]}` (set iteration order not guaranteed). [Read more](../26-collectors-and-optional/unit-26.md#grouping-and-downstream-collectors)

**C.** `Map<String, Set<Integer>>` is incorrect. The classifier `String::length` produces `Integer` keys, not `String` keys, and the downstream collector produces `String` values, not `Integer` values; this option reverses both type roles.

**D.** `ConcurrentMap<Integer, String>` is incorrect. The single-argument-classifier and two-argument-classifier-with-downstream forms of `groupingBy` used here return a plain `Map` (ordinarily backed by a `HashMap`), not a `ConcurrentMap`; a `ConcurrentMap` result requires the explicit `groupingByConcurrent` collector instead.

**E.** "The code does not compile because downstream collectors cannot transform values" is incorrect. Transforming values per group is exactly what a downstream collector such as `Collectors.mapping` is for; composing `groupingBy` with `mapping` and `toSet` is valid and compiles as shown.

## Question 26

**Correct answer:** A, C, and D

**A.** `result` is unmodifiable is correct. `Stream.toList()` always returns an unmodifiable list of the stream's elements, regardless of whether the stream was parallel, unordered, or filtered with `takeWhile`. [Read more](../38-advanced-streams-and-parallel-processing/unit-38.md#collector-anatomy)

**B.** `result` is guaranteed to equal `[1, 2]` is incorrect. `unordered()` removes the pipeline's encounter-order guarantee, and `takeWhile`'s traditional "stop at the first failing element in encounter order" behavior depends on that guarantee; once the stream is unordered and processed in parallel, which elements `takeWhile` includes is no longer pinned to the original `1, 2, 3, 4` sequence.

**C.** `result` may contain only elements satisfying `n < 3` is correct. Regardless of encounter order or parallelism, `takeWhile` only ever passes through elements for which its predicate evaluated to `true`; it never admits an element that fails the predicate, so every element in `result` necessarily satisfies `n < 3`. [Read more](../25-stream-pipelines/unit-25.md#intermediate-operations)

**D.** Encounter-order removal can change how much work `takeWhile` returns is correct. Without `unordered()`, `takeWhile` can rely on encounter order to stop deterministically at the first element that fails the predicate. Removing that ordering constraint lets a parallel evaluation examine chunks in any order, so the specific subset of matching elements `takeWhile` returns, and how much of the source it must examine, is no longer pinned to one deterministic outcome. [Read more](../38-advanced-streams-and-parallel-processing/unit-38.md#order-in-parallel-pipelines)

**E.** `toList()` guarantees an `ArrayList` is incorrect. `Stream.toList()` only guarantees that the returned list is unmodifiable; it does not document or guarantee any particular concrete implementation class such as `ArrayList`.

## Question 27

**Correct answer:** C

**A.** `0` is incorrect. It would require `value` to hold an empty string or a string whose length is `0`, but the `filter` step rejects the blank string entirely, and the `or` fallback then supplies `"fallback"`, which is not empty.

**B.** `2` is incorrect. It would require `value` to still hold the original two-character string `"  "` (two spaces), but `filter(s -> !s.isBlank())` removes that value because `"  ".isBlank()` is `true`, leaving the optional empty before `or` runs.

**C.** `8` is correct. `Optional.of("  ")` holds `"  "`, which `isBlank()` reports as `true`, so `filter(s -> !s.isBlank())` produces an empty optional. `.or(() -> Optional.of("fallback"))` then supplies `Optional.of("fallback")` because the receiver was empty. `value.map(String::length)` computes the length of `"fallback"`, which is `8`, giving `Optional.of(8)`. `orElseThrow()` returns that present value, `8`. [Read more](../26-collectors-and-optional/unit-26.md#optional-consumption-and-transformation)

**D.** `fallback` is incorrect. `value` does hold `Optional.of("fallback")`, but the printed expression is `value.map(String::length).orElseThrow()`, which maps to the string's length, an `int`, not the string itself.

**E.** "It throws `NoSuchElementException`" is incorrect. `or` supplies a present fallback optional before `map` and `orElseThrow` run, so `orElseThrow()` finds a present value and returns it instead of throwing.

## Question 28

**Correct answer:** A and C

**A.** `a` is 2025-02-28 is correct. `date` is `2024-02-29`, valid only because 2024 is a leap year. `plusYears(1)` targets `2025-02-29`, which does not exist because 2025 is not a leap year, so the calculation adjusts to the last valid day of that month, `2025-02-28`. [Read more](../27-date-time/unit-27.md#calendar-arithmetic)

**B.** `a` is 2025-03-01 is incorrect. Java's date-based arithmetic resolves an invalid target day by clamping to the last valid day of the intended month, `2025-02-28`; it does not roll the invalid day forward into the next month.

**C.** `b` is a negative period is correct. `Period.between(a, date)` measures the period needed to get from `a` (`2025-02-28`) to `date` (`2024-02-29`). Because `date` is chronologically before `a`, the resulting period is negative. [Read more](../27-date-time/unit-27.md#period-and-duration)

**D.** "`Period.between` includes time-of-day differences" is incorrect. `Period.between` operates only on `LocalDate` values, which carry no time-of-day component at all, so a `Period` can never represent a time-of-day difference.

**E.** "`date` changes to 2025-02-28" is incorrect. `LocalDate` is immutable; `date.plusYears(1)` returns a new value assigned to `a` and leaves the original `date` referring to `2024-02-29`, unchanged.

## Question 29

**Correct answer:** C

**A.** `01:30` is incorrect. It would require `plusHours(1)` to leave the local time unchanged, but adding a positive duration to a `ZonedDateTime` always advances its represented instant, so the local time cannot stay at `01:30`.

**B.** `02:30` is incorrect. It would require Europe/Paris to have no spring-forward transition between `01:30` and one elapsed hour later, but the runtime's Europe/Paris rules place a one-hour gap starting at `02:00` local time on 2024-03-31, so local clocks skip directly from `01:59:59` to `03:00:00`.

**C.** `03:30` is correct. `time` represents `2024-03-31T01:30` at the standard-time offset `+01:00`. Adding hours to a `ZonedDateTime` advances the underlying instant by exactly that duration, the same way `Duration.ofHours(24)` preserves elapsed seconds rather than calendar wall-clock intent. One real hour later, the instant has crossed the `02:00`-to-`03:00` daylight-saving gap, so the zone's offset has already advanced to `+02:00` by that instant; converting back to local time under the new offset yields `03:30`, reflecting the hour lost to the gap. [Read more](../27-date-time/unit-27.md#step-by-step-execution-trace)

**D.** `04:30` is incorrect. It would require the calculation to advance the local clock by two full hours, but only one hour of elapsed real time is added; the local time appears to jump by two hours only because the gap itself removes an hour of wall-clock time, not because two hours of duration were added.

**E.** "It always throws `DateTimeException`" is incorrect. `time` itself is constructed at a valid, unambiguous local time (`01:30`, before the gap), and `plusHours` on an already-valid `ZonedDateTime` computes a new valid zoned instant without needing to resolve an invalid local value, so no exception is thrown.

## Question 30

**Correct answer:** B and C

**A.** `DateTimeFormatter.ISO_LOCAL_DATE.format(date)` is incorrect. `ISO_LOCAL_DATE` always produces the fixed `uuuu-MM-dd` style ISO text regardless of locale; it is a locale-independent standard format, not a localized one.

**B.** `DateTimeFormatter.ofLocalizedDate(FormatStyle.LONG).withLocale(locale).format(date)` is correct. `ofLocalizedDate` builds a formatter whose textual style, month names, and field ordering depend on the locale supplied through `withLocale`, so different locales produce different formatted text for the same date. [Read more](../28-formatting-locales-and-resources/unit-28.md#date-and-time-formatting)

**C.** `NumberFormat.getCurrencyInstance(locale).format(amount)` is correct. `getCurrencyInstance(locale)` selects currency symbol, digit grouping, and formatting conventions based on the supplied locale, so the same numeric amount renders differently across locales. [Read more](../28-formatting-locales-and-resources/unit-28.md#number-formatting)

**D.** `Integer.toString(1_000)` is incorrect. `Integer.toString` produces a plain, locale-independent digit sequence with no grouping separators or locale-specific symbols; it always renders the same text for the same value regardless of locale.

**E.** `String.valueOf(true)` is incorrect. `String.valueOf(boolean)` always produces the literal text `"true"` or `"false"`; it has no locale-sensitive formatting behavior at all.

## Question 31

**Correct answer:** B

**A.** "Bundle lookup fails because `Store_fr_CA.properties` is absent" is incorrect. The candidate chain for `fr_CA` also includes `Store_fr.properties` and the base `Store.properties`; because at least one candidate in that chain exists, `getBundle` succeeds instead of throwing.

**B.** "The French bundle is selected and `tax` can fall back to the base bundle" is correct. The most specific bundle that actually exists, `Store_fr.properties`, becomes the active bundle for `fr_CA`, but each bundle in the candidate chain keeps a less-specific bundle as its parent. Since `Store_fr.properties` does not define `tax`, lookup continues to its parent, the base `Store.properties`, which does define it, so the key resolves through fallback rather than failing. [Read more](../28-formatting-locales-and-resources/unit-28.md#resource-bundle-lookup)

**C.** "Only `Store_fr_CA.properties` may supply any key" is incorrect. Missing keys in the most specific bundle are exactly what the parent chain exists to cover; both the French bundle and the base bundle can legitimately supply keys for the same lookup.

**D.** "The default locale is always selected before `fr`" is incorrect. The requested locale's own candidate chain (`fr_CA`, then `fr`) is tried before the JVM's default locale ever enters the search, so an existing `fr` bundle is used ahead of any default-locale detour.

**E.** "Parent bundle lookup applies only to class-based bundles" is incorrect. Property-file bundles participate in the same parent-chain fallback as class-based `ListResourceBundle` implementations; the fallback mechanism is a property of `ResourceBundle` lookup generally, not tied to one storage form.

## Question 32

**Correct answer:** B

**A.** `TAB` is incorrect. It would require the second-declared resource (`b`) to close before the first (`a`), printing `B` before `A`, but try-with-resources closes resources in exactly the reverse of their declaration order, so `a` closes first.

**B.** `TBA` is correct. The try body runs first and prints `T`. Resources close in reverse declaration order: `b` (the later-declared resource) closes first and prints `B`, then `a` closes and prints `A`. The full output is `T`, `B`, `A`, concatenated as `TBA`. [Read more](../17-try-with-resources/unit-17.md#resource-mechanics)

**C.** `ABT` is incorrect. It would require both resources to close before the try body executes, but the body always runs to completion (or throws) before any automatic closing begins.

**D.** `BAT` is incorrect. It would require the body's print to happen last, but `System.out.print("T")` executes as soon as the try body runs, before either resource closes.

**E.** "The resource order is unspecified" is incorrect. Try-with-resources guarantees a specific, deterministic order: resources initialize left to right and close in the exact reverse of that order, with no ambiguity left to the implementation.

## Question 33

**Correct answer:** A and C

**A.** "`X` is the primary exception" is correct. When the try body completes abruptly with `X`, Java retains `X` as the primary failure while it proceeds to close every initialized resource, regardless of what those closes themselves throw. [Read more](../17-try-with-resources/unit-17.md#primary-and-suppressed-failures)

**B.** "`Z` replaces every earlier exception" is incorrect. Later close failures never replace the primary exception; they are attached to it with `addSuppressed()` instead, so `X` remains the exception that propagates while `Y` and `Z` become secondary, recorded failures.

**C.** "`Y` and `Z` are suppressed on `X` in that order" is correct. Resources close in reverse declaration order, so the second resource's `close()` (throwing `Y`) runs before the first resource's `close()` (throwing `Z`); each failure is added to `X`'s suppressed list as it is encountered, giving the order `Y` then `Z`. [Read more](../17-try-with-resources/unit-17.md#primary-and-suppressed-failures)

**D.** "Suppressed exceptions are available from `getCause()`" is incorrect. Suppressed failures are retrieved through `getSuppressed()`, which returns an array; `getCause()` reflects a distinct translation relationship between one exception and another, not this attach-while-closing relationship.

**E.** "Resources close in declaration order" is incorrect. Try-with-resources closes resources in the exact reverse of the order in which they were declared, precisely so that a resource can safely depend on resources declared before it.

## Question 34

**Correct answer:** B

**A.** "It prints `1`" is incorrect. It would require the try block's `return 1` to survive untouched, but a `return` executed inside `finally` unconditionally replaces any return already in progress from the try block.

**B.** "It prints `2`" is correct. Java evaluates and tentatively saves the try block's `return 1`, but before that value is actually returned to the caller, `finally` runs; because `finally` itself completes abruptly with its own `return 2`, that new return replaces the pending one, so the method ultimately returns `2`. [Read more](../16-exception-basics/unit-16.md#finally-and-completion)

**C.** "It does not compile because `finally` cannot return" is incorrect. A `return` statement inside `finally` is legal Java syntax; it is a well-known pitfall precisely because it compiles cleanly while silently discarding an earlier return or exception.

**D.** "It throws `IllegalStateException`" is incorrect. Nothing in this code path throws any exception; `finally` completing with its own `return` is a normal, defined control-flow outcome, not an error condition.

**E.** "The result is unspecified" is incorrect. The Java Language Specification defines this behavior precisely: a `return` (or `throw`) from `finally` always replaces whatever completion was pending from the try or catch block, so the printed value is deterministically `2`.

## Question 35

**Correct answer:** A, B, and E

**A.** `Files.isSameFile(path1, path2)` when resolving existing paths is correct. `isSameFile` resolves each path to its real location, following symbolic links along the way, before comparing the two locations for identity. [Read more](../29-paths-and-files/unit-29.md#testing-and-attributes)

**B.** `Files.readAttributes(path, BasicFileAttributes.class)` is correct. Called without a `LinkOption`, this method follows symbolic links by default and reports attributes of the link's target; suppressing that behavior requires explicitly passing `LinkOption.NOFOLLOW_LINKS`. [Read more](../29-paths-and-files/unit-29.md#testing-and-attributes)

**C.** "`Files.delete(symbolicLinkPath)` deletes the target rather than the link" is incorrect. Deleting a path that is itself a symbolic link removes the link entry; it does not follow the link and does not delete whatever file the link points to.

**D.** "`Files.walk(path)` follows directory symbolic links automatically" is incorrect. By default, `Files.walk` and the related visitor-based traversal do not descend through directory symbolic links; following them requires explicitly requesting `FileVisitOption.FOLLOW_LINKS`.

**E.** `Path.toRealPath()` is correct. Called with its default options, `toRealPath()` requires the path to exist, resolves redundant `.`/`..` elements, and follows symbolic links to their ultimate target, unlike the purely syntactic `normalize()`. [Read more](../29-paths-and-files/unit-29.md#resolve-relativize-normalize-and-real-paths)

## Question 36

**Correct answer:** B

**A.** `1` is incorrect. It would require every element of the path, including `archive` and `x.txt`, to collapse away entirely, but `normalize()` only removes redundant `.` segments and cancels a `..` against the single ordinary segment immediately before it; it does not remove unrelated trailing segments.

**B.** `2` is correct. The original path has the elements `orders`, `..`, `archive`, `.`, `x.txt`. `normalize()` is purely syntactic: it cancels `orders` against the following `..` (removing both), drops the `.` segment entirely, and leaves `archive` and `x.txt` as the two remaining name elements, so `getNameCount()` returns `2`. [Read more](../29-paths-and-files/unit-29.md#resolve-relativize-normalize-and-real-paths)

**C.** `3` is incorrect. It would follow only if the `orders`/`..` pair failed to cancel and one of them still counted alongside `archive` and `x.txt`, but a `..` immediately following an ordinary segment always cancels that segment during normalization.

**D.** `5` is incorrect. `5` is the element count of the original, un-normalized path; `getNameCount()` here is called on the result of `normalize()`, which has already removed the canceling pair and the `.` segment.

**E.** "The path must exist or an exception is thrown" is incorrect. `normalize()` is a purely syntactic, string-level operation on the path's elements; unlike `toRealPath()`, it performs no filesystem access and never requires the path to exist.

## Question 37

**Correct answer:** B and D

**A.** "Static fields are part of each object's default serialized state" is incorrect. Default serialization captures only non-static, non-transient instance fields; static fields belong to the class itself, not to any one instance, and are never written as part of an object's serialized form.

**B.** "A non-transient field's object must be serializable when reached during writing" is correct. Default serialization walks every non-static, non-transient field reachable from the object graph; if any such field refers to an object whose class is not serializable, writing fails at runtime with `NotSerializableException`. [Read more](../31-serialization/unit-31.md#serializable-graphs)

**C.** "Constructors of serializable classes always run during deserialization" is incorrect. Ordinary deserialization does not invoke the serializable class's own constructors at all; its fields are instead restored directly from the stream data.

**D.** "The first non-serializable superclass's no-argument constructor participates during deserialization" is correct. When a serializable class extends a non-serializable superclass, deserialization must run that nearest non-serializable ancestor's accessible no-argument constructor to initialize its state, since that ancestor's fields cannot be restored from the stream. [Read more](../31-serialization/unit-31.md#constructors-and-inheritance)

**E.** "`serialVersionUID` is required syntactically for compilation" is incorrect. Declaring `serialVersionUID` is optional; when it is omitted, the JVM computes one automatically from class details, though an explicit declaration is recommended so unrelated source changes cannot silently change the computed value.

## Question 38

**Correct answer:** A

**A.** "It prints `2`" is correct. `Files.lines` splits the file's content into logical lines and strips whichever terminator each line uses, whether `\n`, `\r`, or `\r\n`, without including it in the returned string; the file contains two lines, `A` and `B`, each of length `1`, so `mapToInt(String::length).sum()` yields `1 + 1 = 2`. [Read more](../29-paths-and-files/unit-29.md#listing-and-searching)

**B.** "It prints `3` because one carriage return remains" is incorrect. `Files.lines` recognizes `\r\n` as a single line terminator and removes it entirely from the returned line; it does not leave a stray `\r` character behind on the `A` line.

**C.** "It prints `4` because line terminators are included" is incorrect. Line terminators are consumed as delimiters and are never included in the strings that `Files.lines` produces; each returned line contains only its content.

**D.** "It throws because the stream cannot be closed explicitly" is incorrect. The stream returned by `Files.lines` is resource-backed and is meant to be closed, which the try-with-resources statement here does correctly; nothing about closing it through try-with-resources is disallowed.

**E.** "The result depends on the host line separator" is incorrect. `Files.lines` recognizes `\n`, `\r`, and `\r\n` as line terminators uniformly regardless of the platform's own `line.separator` system property, so the same file produces the same line count and lengths on every platform.

## Question 39

**Correct answer:** A and B

**A.** "A successful call to `Thread.start()` before actions in the started thread" is correct. Starting a thread establishes a happens-before edge: every action the starting thread performed before calling `start()` is guaranteed visible to the actions the new thread performs after it begins running. [Read more](../34-threads-and-virtual-threads/unit-34.md#happens-before-in-practical-terms)

**B.** "All writes by a thread before another thread successfully returns from `join()` on it" is correct. A successful return from `join()` establishes a happens-before edge in the other direction: every action the joined thread performed before terminating becomes visible to the thread that joined it. [Read more](../34-threads-and-virtual-threads/unit-34.md#happens-before-in-practical-terms)

**C.** "Two unsynchronized reads of the same ordinary field" is incorrect. Merely reading an ordinary (non-volatile) field from two threads establishes no ordering guarantee at all; without some synchronization action connecting the threads, neither read is guaranteed to see any particular write from the other.

**D.** "Calling `Thread.yield()` before reading a field" is incorrect. `Thread.yield()` is only a scheduling hint that may let other runnable threads run; it participates in no happens-before relationship and provides no visibility guarantee for any field.

**E.** "Merely placing two tasks in the same executor" is incorrect. Submission alone creates no guaranteed ordering between the submitting thread's prior actions and a task's execution; the properties that do apply come from the specific handoff mechanics of the executor and its queue, not from mere co-membership in the same executor.

## Question 40

**Correct answer:** B

**A.** "Only `0`" is incorrect. It would require Thread 2 to never observe the write to `data`, but the happens-before edge created by the volatile field rules out this outcome once `ready` has been observed as `true`.

**B.** "Only `42`" is correct. `ready` is `volatile`, so Thread 1's write `box.data = 42` happens-before its later write `box.ready = true`, and that volatile write happens-before any read by Thread 2 that observes `ready == true`. By transitivity, Thread 2's read of `box.data` after observing `ready == true` is guaranteed to see `42`, the value written before the volatile flag was set. [Read more](../33-executors-and-synchronization/unit-33.md#volatile-atomicity-and-visibility)

**C.** "Either `0` or `42`" is incorrect. This would describe the field without the volatile guarantee, where visibility is not guaranteed; here `ready` being volatile and successfully observed as `true` rules out ever seeing the stale `0`.

**D.** "Any integer" is incorrect. `data` is only ever written once, to `42`, before `ready` is set; there is no code path or memory-model rule that could produce a torn or arbitrary value for a plain `int` field written by a single thread.

**E.** "The code cannot compile because fields are shared" is incorrect. Sharing an object's fields across threads is ordinary Java and compiles without issue; the Java Memory Model governs the visibility and ordering of such shared access at runtime, not compilation.

## Question 41

**Correct answer:** A, B, and D

**A.** `execute(Runnable)` has no `Future` result is correct. `execute` is declared on `Executor` and returns `void`; it submits work for the executor to run but hands the caller no handle for waiting on completion or retrieving a result. [Read more](../33-executors-and-synchronization/unit-33.md#tasks-submission-and-results)

**B.** `submit(Callable<T>)` returns `Future<T>` is correct. `submit` is declared on `ExecutorService` specifically so callers can track a task's outcome; the `Callable<T>` overload returns a `Future<T>` whose `get()` yields the value produced by `call()`. [Read more](../33-executors-and-synchronization/unit-33.md#tasks-submission-and-results)

**C.** "An exception from a submitted task is rethrown directly by `submit` on the submitting thread" is incorrect. `submit` returns its future immediately and does not block on the task's outcome at all; an exception thrown by the task is captured and stored in the future, only surfacing later, wrapped in `ExecutionException`, when the caller calls `get()`.

**D.** `Future.get()` can wrap task failure in `ExecutionException` is correct. When the underlying task completes by throwing, `get()` reports that failure by throwing `ExecutionException`, whose `getCause()` exposes the original exception from the task. [Read more](../33-executors-and-synchronization/unit-33.md#future-states-and-failures)

**E.** "`shutdown()` interrupts every running task immediately" is incorrect. `shutdown()` only rejects new submissions and lets already-submitted tasks run to completion; attempting to interrupt running tasks is the behavior of `shutdownNow()`, not `shutdown()`.

## Question 42

**Correct answer:** A

**A.** "It prints `done` and closing waits for submitted tasks to finish" is correct. `executor.submit(...)` schedules the lambda on a new virtual thread and returns a `Future<String>`; `future.get()` blocks until that task completes and returns `"done"`, which is printed. When the try-with-resources block exits, `ExecutorService.close()` performs an orderly shutdown that waits for already-submitted tasks to finish before returning. [Read more](../33-executors-and-synchronization/unit-33.md#executor-types-and-lifecycle)

**B.** "It does not compile because executors are not `AutoCloseable` in Java 21" is incorrect. `ExecutorService` extends `AutoCloseable`, so using it as a try-with-resources resource compiles and behaves exactly as shown.

**C.** "It always prints before the task starts" is incorrect. `future.get()` blocks the calling thread until the submitted task actually completes, so the `println` cannot execute before the task has produced its result.

**D.** "It creates one platform thread pool of fixed size" is incorrect. `newVirtualThreadPerTaskExecutor()` starts a new virtual thread for each submitted task rather than reusing a fixed-size pool of platform threads; it is not a bounded pool at all.

**E.** "`future.get()` returns `null` for every `Callable`" is incorrect. `get()` returns whatever value the `Callable` produced from `call()`; here the lambda evaluates to `"done"`, so `get()` returns that string, not `null`.

## Question 43

**Correct answer:** B and C

**A.** "Declare `count` volatile and make no other change" is incorrect. `volatile` only guarantees visibility of writes across threads; it does not make the read-modify-write sequence behind `count++` atomic, so two threads can still race and lose an increment.

**B.** "Guard every access participating in the invariant with the same lock" is correct. Wrapping every read and write of `count` in the same monitor or `Lock` serializes the compound operation so no other thread can observe or interleave with it mid-update, making the increment safe. [Read more](../33-executors-and-synchronization/unit-33.md#volatile-atomicity-and-visibility)

**C.** "Replace it with `AtomicInteger.incrementAndGet()`" is correct. `AtomicInteger` provides indivisible compound operations such as `incrementAndGet`, so the read, increment, and write happen as one atomic step without needing external locking. [Read more](../33-executors-and-synchronization/unit-33.md#volatile-atomicity-and-visibility)

**D.** "Call `Thread.onSpinWait()` before incrementing" is incorrect. `onSpinWait()` is a performance hint for busy-wait loops that lets the runtime optimize spinning; it has no effect on the atomicity of a subsequent read-modify-write operation.

**E.** "Store the counter in an ordinary one-element array" is incorrect. Wrapping `count` in an array changes how the reference is shared but does not change the read-modify-write nature of incrementing the element; concurrent increments on the array slot remain just as unsafe.

## Question 44

**Correct answer:** A

**A.** "`shop.app` can compile ordinary access to public `shop.model` types" is correct. `exports shop.model to shop.app` is a qualified export that grants `shop.app` ordinary compile-time and runtime access to `shop.model`'s public types and members, exactly as an unqualified export would for every reader. [Read more](../32-modules-and-packages/unit-32.md#exports-opens-and-services)

**B.** "`shop.app` gains deep reflection into private model fields" is incorrect. Deep reflective access is granted by `opens`, not `exports`; `shop.model` is opened only to `shop.mapper`, so `shop.app` receives ordinary access but no reflective access to non-public members.

**C.** "`shop.mapper` can import model types solely because the package is open to it" is incorrect. `opens ... to shop.mapper` grants `shop.mapper` deep reflective access, not ordinary compile-time importability; without an accompanying `exports` naming `shop.mapper`, its source code cannot compile ordinary references to `shop.model` types.

**D.** "Every module can import `shop.model`" is incorrect. The export is qualified to `shop.app` alone; modules other than the named target receive no compile-time or runtime access through this declaration.

**E.** "`opens` makes `requires shop.api` unnecessary for all operations" is incorrect. A module must still declare `requires shop.api` to read the module and resolve the module graph; `opens` only changes what reflective access is permitted once that readability already exists.

## Question 45

**Correct answer:** A, B, and D

**A.** "A consumer declares `uses service.Type`" is correct. A module that wants to discover providers of a service declares `uses service.Type`, which is how it registers itself as a consumer with the module system. [Read more](../40-jpms-services-and-reflection/unit-40.md#services-as-a-discovery-boundary)

**B.** "A provider declares `provides service.Type with impl.Type`" is correct. A module that supplies an implementation registers it with `provides service.Type with impl.Type`, telling `ServiceLoader` which class to instantiate for that service type. [Read more](../40-jpms-services-and-reflection/unit-40.md#services-as-a-discovery-boundary)

**C.** "The consumer must require each provider implementation module" is incorrect. Services exist precisely to decouple consumers from providers; a consumer requires only the service's API module and discovers providers dynamically through `ServiceLoader`, without ever requiring a specific provider module.

**D.** "A provider implementation package need not be exported solely for service loading" is correct. The service type itself needs to be accessible from an exported API package, but the provider's implementation class can remain in a concealed, unexported package and still be located and instantiated through the `provides` declaration. [Read more](../32-modules-and-packages/unit-32.md#exports-opens-and-services)

**E.** "Provider order from `ServiceLoader` is a portable priority mechanism" is incorrect. `ServiceLoader` does not document or guarantee any particular provider ordering as a priority contract; relying on iteration order for business priority is unsafe, and explicit provider metadata should be used instead.

## Question 46

**Correct answer:** A

**A.** "`reports.app` reads `data.api` through the transitive edge" is correct. `reports.api` declares `requires transitive data.api`, so any module that requires `reports.api`, including `reports.app`, automatically also reads `data.api` without declaring its own `requires data.api`. [Read more](../32-modules-and-packages/unit-32.md#module-descriptor-mechanics)

**B.** "`data.api` reads `reports.app`" is incorrect. Readability edges point from the requiring module to the required module; nothing in either descriptor gives `data.api` a reason to read `reports.app`, and dependencies never flow in that reverse direction here.

**C.** "Classes from `data.api` are copied into `reports.api`" is incorrect. Module dependencies express readability relationships between separately compiled and packaged modules; `requires transitive` never copies or merges another module's classes into the requiring module.

**D.** "Every package in `data.api` is exported automatically" is incorrect. `requires transitive` only propagates readability of the `data.api` module itself to further consumers; it says nothing about which of `data.api`'s own packages are exported, which remains governed solely by `data.api`'s own `exports` directives.

**E.** "`reports.api` becomes an automatic module" is incorrect. `reports.api` is an explicit named module with its own `module-info.java` declaring `requires transitive` and `exports`; automatic modules are unnamed-module-adjacent constructs derived from plain JARs on the module path, not modules with their own descriptors.

## Question 47

**Correct answer:** B and C

**A.** "`PreparedStatement` parameter indexes begin at zero" is incorrect. JDBC parameter placeholders are indexed starting at one, so the first `?` is set with index `1`, not `0`.

**B.** "`executeQuery()` is intended for statements producing a `ResultSet`" is correct. `executeQuery` is the method used for SQL that returns rows, yielding a `ResultSet`; data-changing statements instead use `executeUpdate`, which returns an affected-row count. [Read more](../43-jdbc-and-transactions/unit-43.md#persistence-execution)

**C.** "A new connection commonly begins in auto-commit mode unless configured otherwise" is correct. A freshly obtained `Connection` normally starts with auto-commit enabled, so each individual statement commits as its own transaction until `setAutoCommit(false)` is called to begin explicit transaction management. [Read more](../43-jdbc-and-transactions/unit-43.md#persistence-execution)

**D.** "Calling `rollback()` commits pending changes before undoing them" is incorrect. `rollback()` undoes the changes made since the last commit or the start of the transaction; it does not commit anything first, since committing would make those changes durable rather than reversible.

**E.** "Closing a `ResultSet` always closes every `Connection` in the application" is incorrect. Closing a `ResultSet` releases that cursor's resources and, depending on the driver, may close its owning `Statement`, but it has no effect on unrelated `Connection` objects elsewhere in the application.

## Question 48

**Correct answer:** B

**A.** "Each update commits immediately despite `setAutoCommit(false)`" is incorrect. `setAutoCommit(false)` disables per-statement commits, so neither `executeUpdate` call commits on its own; both remain pending until `connection.commit()` runs.

**B.** "Both successful statements commit together; an SQL failure before commit reaches rollback" is correct. With auto-commit disabled, the inventory update and the audit-log insert are grouped into one transaction; if both `executeUpdate` calls succeed, `commit()` makes both durable together, and if an `SQLException` is thrown before `commit()` runs, the catch block calls `rollback()` to undo any partial changes before rethrowing. [Read more](../43-jdbc-and-transactions/unit-43.md#checkout-transaction)

**C.** "`PreparedStatement` cannot be used in a transaction" is incorrect. `PreparedStatement` participates in transactions exactly like any other JDBC statement type; nothing about parameterized SQL prevents it from running under explicit `setAutoCommit(false)` transaction control.

**D.** "`commit()` must be called before executing statements" is incorrect. Statements are executed first, and `commit()` is called afterward, only once every statement in the transaction has succeeded, to make their combined effect durable.

**E.** "Parameter index `1` causes an exception because indexes start at zero" is incorrect. JDBC parameter indexes are one-based, so `setString(1, "A-1")` correctly targets the first placeholder; no exception results from using index `1`.

## Question 49

**Correct answer:** A and B

**A.** `@Audit("order")` is valid on a class is correct. `@Target` includes `ElementType.TYPE`, permitting use on a class, and because `value` is the only element supplied, the shorthand form that omits the element name is allowed. [Read more](../39-annotations-and-logging/unit-39.md#annotation-use-syntax)

**B.** `@Audit(value="order", level=2)` is valid on a method is correct. `ElementType.METHOD` is part of `@Target`, and supplying both elements by name, `value` and `level`, is always legal syntax regardless of whether an element has a default. [Read more](../39-annotations-and-logging/unit-39.md#annotation-use-syntax)

**C.** "`@Audit` is valid because every element has a default" is incorrect. Only `level` declares a default value (`1`); `value` has no default, so any use of `@Audit` must still supply a `value`, and a bare `@Audit` with no elements would not compile.

**D.** "Runtime reflection cannot read it" is incorrect. `@Retention(RetentionPolicy.RUNTIME)` specifically keeps the annotation available in the class file and visible to runtime reflection, so code can read `@Audit` instances through `getAnnotation` and similar reflective calls.

**E.** "It is automatically inherited by subclasses" is incorrect. Inheritance across subclasses requires the annotation type itself to be meta-annotated with `@Inherited`; `Audit` declares no such meta-annotation, so it is not propagated to subclasses automatically.

## Question 50

**Correct answer:** A, B, and C

**A.** Duplicate key `A` is merged to value `400` is correct. Two `Order` records share the key `"A"` (totals `100` and `300`); the four-argument `toMap` supplies `Integer::sum` as its merge function, so the colliding values are combined as `100 + 300 = 400` instead of throwing. [Read more](../38-advanced-streams-and-parallel-processing/unit-38.md#tomap-and-duplicate-keys)

**B.** The supplied map is sorted by key is correct. The fourth argument to `toMap` is `TreeMap::new`, which supplies a `TreeMap` as the collecting map, and `TreeMap` maintains its entries in natural key order rather than insertion order. [Read more](../38-advanced-streams-and-parallel-processing/unit-38.md#tomap-and-duplicate-keys)

**C.** The switch prints `A:high` is correct. `totals.firstEntry()` on the sorted `TreeMap` returns the entry for key `"A"` with merged value `400`; the switch's guarded case `Integer value when value > 300` matches because `400 > 300`, producing `entry.getKey() + ":high"`, which is `"A:high"`. [Read more](../15-records-sealed-and-patterns/unit-15.md#pattern-switch-mechanics)

**D.** "The switch is non-exhaustive and fails compilation" is incorrect. The switch includes a `default` arm alongside the guarded `Integer` pattern, so every possible `int` value is covered and the switch expression compiles as exhaustive.

**E.** "`toMap` always returns `HashMap`, ignoring its map supplier" is incorrect. The four-argument `toMap` overload exists specifically to let callers supply the resulting map's implementation; here it honors the supplied `TreeMap::new` factory rather than defaulting to `HashMap`.
