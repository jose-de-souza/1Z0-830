[Index](../README.md) | Previous: [24 Maps and Generics](../24-maps-and-generics/unit-24.md) | Next: [26 Lambdas and Functional Interfaces](../26-functional-interfaces-and-lambdas/unit-26.md)

# Deques and Wildcard Generics

| | |
| --- | --- |
| Exam objective | Working with Arrays and Collections: create arrays, `List`, `Set`, `Map` and `Deque` collections, and add, remove, update, retrieve and sort their elements. This unit covers `Deque` in full. It also covers wildcards in generic types, which the exam expects although the objective does not name them. |
| Prerequisites | [Unit 23](../23-sets-queues-and-ordering/unit-23.md) (queues, `Comparable`) and [Unit 24](../24-maps-and-generics/unit-24.md) (generic classes and methods, erasure). |
| Study time | About 5 hours: 2 hours of reading, 1.5 hours for the quiz, 1.5 hours for the lab. |

## Goal

After this unit you can name, for every method of `Deque`, the end it works on and what it does on an empty deque, and follow any mix of queue calls and stack calls. You can say why a `List<Integer>` cannot be used where a `List<Number>` is asked for, and which of the three wildcards makes it usable. For a variable of each wildcard type you can say what may be read from it and what may be added to it. And you can read and write a method header that uses `? extends` and `? super` together.

## First Mental Model

**Deque.** A deque is a row of elements with two open ends. At each end you can add, take and look. That makes six operations, and for each of them there is a method that throws when it cannot do its work and one that returns a special value. Twelve methods, then, and all the other method names of `Deque`, the ones inherited from `Queue` and the stack names, are second names for some of the twelve. Learn the twelve as a table and the second names as a list.

**Wildcards.** A `List<Integer>` promises two things: everything you read from it is an `Integer`, and it accepts any `Integer` you add. A `List<Number>` promises the same two things for `Number`. Neither list can stand in for the other, because each would break one of the other's promises. A wildcard type gives up one of the two promises and can therefore accept more lists:

- `List<? extends Number>` promises only what you read: a `Number`. It accepts a `List<Integer>`, a `List<Double>`, a `List<Number>`.
- `List<? super Integer>` promises only what you may add: an `Integer`. It accepts a `List<Integer>`, a `List<Number>`, a `List<Object>`.

## Vocabulary

| Term | Meaning |
| --- | --- |
| invariant | Said of generic types: `List<Integer>` and `List<Number>` are unrelated, although `Integer` is a subtype of `Number`. |
| wildcard | The question mark as a type argument: some type that this code does not know. |
| upper-bounded wildcard | `? extends Number`: an unknown type that is `Number` or a subtype of it. |
| lower-bounded wildcard | `? super Integer`: an unknown type that is `Integer` or a supertype of it. |
| unbounded wildcard | `?` alone: any type. |
| producer | A collection that a method only reads from. |
| consumer | A collection that a method only adds to. |
| capture | The compiler's name for the unknown type behind a wildcard; it appears in error messages as `CAP#1`. |
| heap pollution | A variable of a generic type that refers to an object which does not fit its type argument. |
| `@SafeVarargs` | An annotation by which the author of a method states that its generic varargs parameter is used safely. |

## Run This Unit

Open a terminal in this folder. The main example schedules fulfilment jobs: `FulfillmentWorkQueue` uses a deque as a queue with a fast lane, `FulfillmentHistory` uses one as a stack, `GenericTransfers` has four generic methods with wildcards, and `FulfillmentGenericsApplication` runs them. `FulfillmentJob` is the record they work on.

```sh
javac --release 21 -Xlint:all -Werror FulfillmentJob.java FulfillmentHistory.java FulfillmentWorkQueue.java GenericTransfers.java FulfillmentGenericsApplication.java
java FulfillmentGenericsApplication
```

Expected output:

```text
Queue: next=O-1100 tail=O-1102 remaining=[FulfillmentJob[orderId=O-1101, priority=1], FulfillmentJob[orderId=O-1102, priority=2]]
History: undo=LABELED latest=PACKED
Generics: combined=3 audit=3 greatest=O-1100
Numbers: total=1751.5
Empty: poll=FulfillmentJob[orderId=O-1101, priority=1]/FulfillmentJob[orderId=O-1102, priority=2] peek=null
```

The [Worked Trace](#worked-trace) follows the five lines.

## Deque Method Families

**Rule: `Deque` has twelve basic methods, two for each of add, take and look at each end; one of the two throws on failure, the other returns `false` or `null`.**

| | Front, throws | Front, special value | Back, throws | Back, special value |
| --- | --- | --- | --- | --- |
| add | `addFirst(e)` | `offerFirst(e)` | `addLast(e)` | `offerLast(e)` |
| take | `removeFirst()` | `pollFirst()` | `removeLast()` | `pollLast()` |
| look | `getFirst()` | `peekFirst()` | `getLast()` | `peekLast()` |

The other names:

| Name | Is the same as | Comes from |
| --- | --- | --- |
| `add(e)` | `addLast(e)` | `Queue` |
| `offer(e)` | `offerLast(e)` | `Queue` |
| `remove()` | `removeFirst()` | `Queue` |
| `poll()` | `pollFirst()` | `Queue` |
| `element()` | `getFirst()` | `Queue` |
| `peek()` | `peekFirst()` | `Queue` |
| `push(e)` | `addFirst(e)` | stack |
| `pop()` | `removeFirst()` | stack |

So everything inherited from `Queue` adds at the back and takes at the front, and the three stack methods, `push`, `pop` and `peek`, all work at the front. There is no method without `First` or `Last` in its name that takes from the back.

`DequeFamilies.java` uses seven different ways of adding and prints the result, then every way of looking and of taking. On the empty deque the two groups separate:

```text
removeFirst throws, pollFirst=null, getFirst throws, peekFirst=null, pop throws, poll=null, remove throws, element throws, peek=null
```

The methods whose names start with `poll` and `peek` return `null`. The others, `remove`, `get`, `element` and `pop`, throw `NoSuchElementException`. The adding methods only fail on a deque with a size limit, which `ArrayDeque` is not.

Two more methods reach into the middle: `removeFirstOccurrence(x)` and `removeLastOccurrence(x)`. And `descendingIterator()` walks from the back to the front.

```sh
javac --release 21 -Xlint:all -Werror DequeFamilies.java
java DequeFamilies
```

Expected output:

```text
[start, a, b, c, d, e, f] 7
start start start start | f f
start a b c d | f e []
removeFirst throws, pollFirst=null, getFirst throws, peekFirst=null, pop throws, poll=null, remove throws, element throws, peek=null
[y, x, z] zxy true
```

## Stack and Queue Use

**Rule: a deque used with `push` and `pop` is a stack, last in, first out; used with `offer` and `poll` it is a queue, first in, first out. The deque itself is the same; only the calls differ.**

`DequeImplementations.java` gives the same three steps to two deques:

```java
for (String step : List.of("pick", "pack", "label")) {
    stack.push(step);
    queue.offer(step);
}
System.out.println(stack + " " + queue);
```

A deque prints from front to back: `[label, pack, pick]` for the stack and `[pick, pack, label]` for the queue. Taking from the front gives `label` from the one and `pick` from the other.

Two classes implement `Deque`:

| | `ArrayDeque` | `LinkedList` |
| --- | --- | --- |
| also a `List`? | no: no `get(index)` | yes |
| `null` elements | `NullPointerException` | allowed |
| typical use | every stack and queue | when access by index is also needed |

`LinkedList` accepting `null` has an unpleasant consequence: `poll()` and `peek()` return `null` for an empty deque and also for a `null` element at the front.

```java
linked.add(null);
System.out.println(linked.size() + " " + linked.peek() + " " + linked.poll() + " " + linked.size() + " "
        + linked.poll());
```

The first `poll()` removed an element, and the second found the deque empty; both returned `null`.

The old class `java.util.Stack` still exists. New code uses a `Deque`.

```sh
javac --release 21 -Xlint:all -Werror DequeImplementations.java
java DequeImplementations
```

Expected output:

```text
[label, pack, pick] [pick, pack, label]
label pack | pick pack
[start, a, inserted, b, c] a c 4
1 null null 0 null
ArrayDeque rejects null
```

## Generic Invariance

**Rule: `List<Integer>` is not a subtype of `List<Number>`. Generic types with different type arguments are unrelated, whatever the relation between the arguments.**

The elements are a different matter: an `Integer` is a `Number`, so an `Integer` can be added to a `List<Number>`, and `integers.get(0)` can be assigned to a `Number` variable. What cannot be done is to treat the whole list as a `List<Number>`.

`Invariance.java` has a method that asks for exactly a `List<Number>`:

```java
static double sumOfNumbers(List<Number> numbers) {
```

`sumOfNumbers(integers)` does not compile. The reason is the second promise from the mental model. If the call were allowed, the method could execute `numbers.add(2.5)`, which is legal for a `List<Number>`, and a `Double` would sit in a list of `Integer`.

Arrays took the other decision long before generics existed, and Unit 20 showed the price:

```java
Integer[] integerArray = {1, 2, 3};
Number[] numberArray = integerArray;
try {
    numberArray[0] = 2.5;
} catch (ArrayStoreException problem) {
```

An array knows its element type at run time and can check each store. A list has lost its type argument to erasure (Unit 24) and could not check anything, so the compiler has to refuse the assignment.

The method that does accept all three lists is declared with a wildcard:

```java
static double sumOfAny(List<? extends Number> numbers) {
```

```sh
javac --release 21 -Xlint:all -Werror Invariance.java
java Invariance
```

Expected output:

```text
1 [1, 2.5, 1, 2, 3] 9.5
6.0 9.5 4.0
arrays allow the assignment and fail when the program runs
```

## Upper-Bounded Wildcards

**Rule: from a `List<? extends Number>` you can read every element as a `Number`; you cannot add anything to it except `null`.**

`UpperBounds.java`:

```java
List<? extends Number> view = integers;
Number first = view.get(0);
Object alsoFine = view.get(1);
```

The variable may refer to a `List<Integer>`, a `List<Double>` or a `List<Number>`. Whichever it is, what comes out is at least a `Number`.

Adding is refused for the same reason that made invariance necessary. The compiler does not know which list is behind the variable. `view.add(3)` would be wrong for a `List<Double>`, and `view.add(2.5)` would be wrong for a `List<Integer>`, so no value of any type is accepted. `null` is the exception, because `null` fits every type.

This does not make the list read-only:

```java
view.add(null);
System.out.print(view + " ");
view.remove(null);
view.remove(Integer.valueOf(4));
integers.add(7);
```

`remove(Object)`, `clear()` and `contains(Object)` do not have the type parameter in their parameter lists, so they stay usable. And the list can still be changed through its other variable, `integers`.

```sh
javac --release 21 -Xlint:all -Werror UpperBounds.java
java UpperBounds
```

Expected output:

```text
4 9 3 true
[4, 9, 2, null] [9, 2, 7] 9 1.5
Double
```

## Lower-Bounded Wildcards

**Rule: to a `List<? super Integer>` you can add any `Integer`; what you read from it is only known to be an `Object`.**

`LowerBounds.java`:

```java
static void addDefaults(List<? super Integer> target) {
    target.add(1);
    target.add(Integer.valueOf(2));
}
```

The method is called with a `List<Integer>`, a `List<Number>` and a `List<Object>`. Each of them can hold an `Integer`, and that is all the method needs to know.

Reading is where the knowledge ends:

```java
List<? super Integer> sink = numbers;
sink.add(3);
Object read = sink.get(0);
```

The list might be a `List<Object>` that contains strings, so `Integer x = sink.get(0)` does not compile, and neither does `Number x = sink.get(0)`. `Object` always works.

What may be added is an `Integer`, or an object of a subclass of `Integer` if there were one. A `Number` or an `Object` may not be added: the list might be a `List<Integer>`. The word `super` describes the lists that the variable accepts. It does not widen what you may put in.

The two bounded wildcards side by side:

| | `List<? extends Number>` | `List<? super Integer>` |
| --- | --- | --- |
| accepts | `List<Number>`, `List<Integer>`, `List<Double>`, ... | `List<Integer>`, `List<Number>`, `List<Object>` |
| `get` returns | `Number` | `Object` |
| `add` accepts | only `null` | `Integer` |

```sh
javac --release 21 -Xlint:all -Werror LowerBounds.java
java LowerBounds
```

Expected output:

```text
[1, 2] [0.5, 1, 2] [text, 1, 2]
0.5 4 true
```

## Unbounded Wildcards

**Rule: `List<?>` is a list of some unknown type: it accepts every list, gives out `Object`, and takes nothing but `null`.**

`Unbounded.java` has methods that work with lists of anything, because they only use what every object has:

```java
static String describe(List<?> list) {
    StringBuilder text = new StringBuilder(list.size() + ":");
    for (Object element : list) {
        text.append(' ').append(element);
    }
    return text.toString();
}
```

Three types that look alike must be kept apart:

| Parameter type | Accepts a `List<String>`? | May add to it? |
| --- | --- | --- |
| `List<Object>` | No. Invariance. | Yes, anything. |
| `List<?>` | Yes. | Only `null`. |
| `List`, the raw type | Yes, with a warning. | Anything, unchecked. This is how heap pollution starts. |

`List<?>` is `List<? extends Object>` written shorter.

Where a wildcard may stand:

- As a type argument in the type of a variable, a parameter, a field or a return type.
- Not after `new`: `new ArrayList<?>()` does not compile. An object has to be created with a definite type argument, or with the diamond.
- Not as the name of a type parameter: `class Box<?>` and `static <?> void run()` do not compile.
- A type parameter can have an upper bound, `<T extends Number>`, but no lower bound: `<T super Integer>` does not compile. Only wildcards have `super`.

```sh
javac --release 21 -Xlint:all -Werror Unbounded.java
java Unbounded
```

Expected output:

```text
2: KB-21 MS-10 | 2: 8 3
MS-10 1 [MS-10, null]
true
```

## Producers and Consumers

**Rule: a parameter that the method only reads from is declared with `? extends`; one that it only adds to is declared with `? super`. In short: producer `extends`, consumer `super`.**

`Transfers.java`:

```java
static <T> void copy(Collection<? extends T> source, Collection<? super T> target) {
    for (T element : source) {
        target.add(element);
    }
}
```

The source produces elements of type `T`; a collection of any subtype of `T` will do. The target consumes them; a collection of any supertype of `T` will do. With these two wildcards the method copies from a `List<Integer>` into a `List<Number>` or a `List<Object>`. Declared as `copy(Collection<T> source, Collection<T> target)`, it would accept only two collections with exactly the same type argument.

For a call to compile there must be one type `T` that satisfies both parameters. From a `List<Integer>` to a `List<Number>`, `T` can be `Integer` or `Number`. From a `List<Number>` to a `List<Integer>` there is none, and the call is rejected.

The same idea applies to `Comparable`:

```java
static <T extends Comparable<? super T>> T greatest(Collection<? extends T> values) {
```

A `Comparable` consumes the object it is compared with. `Comparable<? super T>` says: `T` can be compared with itself, or its superclass already could. The file needs that for `ExpressParcel`, which inherits `compareTo(Parcel)` from `Parcel` and is therefore a `Comparable<Parcel>` and not a `Comparable<ExpressParcel>`. With the simpler bound `<T extends Comparable<T>>` of Unit 24, `greatest(express)` could not return an `ExpressParcel`.

You will meet these headers in the library: `Collections.sort(List<T> list)` with `<T extends Comparable<? super T>>`, `list.sort(Comparator<? super E> c)`, `collection.addAll(Collection<? extends E> c)`.

```sh
javac --release 21 -Xlint:all -Werror Transfers.java
java Transfers
```

Expected output:

```text
[0.5, 1, 2, 3] [1, 2, 3, 0.5, 1, 2, 3]
12 3 kb
```

## Generic Varargs and @SafeVarargs

**Rule: a varargs parameter of a generic type makes the compiler warn; `@SafeVarargs` removes the warning and is allowed only on methods that cannot be overridden.**

A varargs parameter is an array (Unit 9), and an array of a generic type cannot be checked when the program runs: for `T... items` or `List<String>... groups` the array that is really created is an `Object[]` or a `List[]`. A method could store something wrong in it, which would be heap pollution. So the compiler warns at the declaration and at every call.

A method that only reads its varargs array is safe, and its author can say so. `SafeVarargsDemo.java`:

```java
@SafeVarargs
static <T> List<T> listOf(T... items) {
    List<T> result = new ArrayList<>();
    for (T item : items) {
        result.add(item);
    }
    return result;
}
```

The annotation is a statement by the programmer. The compiler does not verify it. It only checks where the annotation stands:

| On | Allowed? |
| --- | --- |
| a static method | yes |
| a final instance method | yes |
| a private instance method | yes |
| a constructor | yes |
| an instance method that can be overridden | no: an overriding method would not be bound by the statement |
| a method without a varargs parameter | no |

Without the annotation, the four methods of the file would each fail to compile under `-Xlint:all -Werror`.

```sh
javac --release 21 -Xlint:all -Werror SafeVarargsDemo.java
java SafeVarargsDemo
```

Expected output:

```text
[KB-21, MS-10] [1, 2, 2.5] 2 3
```

## Exam Traps

Each trap is a file in [`traps/`](traps) that you can run with `java traps/Trap01.java`. The corrected version is next to it, as `Trap01Fixed.java`.

**Trap 1: a list of a subtype assigned to a list of the supertype.**

```java
List<Integer> integers = new ArrayList<>(List.of(1, 2));
List<Number> numbers = integers;
```

```text
error: incompatible types: List<Integer> cannot be converted to List<Number>
```

Fix: `List<? extends Number> numbers = integers;`.

**Trap 2: adding through `? extends`.**

```java
List<? extends Number> numbers = new ArrayList<Integer>();
numbers.add(Integer.valueOf(3));
```

```text
error: no suitable method found for add(Integer)
    (argument mismatch; Integer cannot be converted to CAP#1)
```

That you can see an `ArrayList<Integer>` on the same line does not help; the compiler goes by the type of the variable. `CAP#1` is its name for the unknown type. Fix: `List<? super Integer>`, if adding is the purpose.

**Trap 3: reading a specific type through `? super`.**

```java
List<? super Integer> numbers = new ArrayList<Number>(List.of(3));
Integer first = numbers.get(0);
```

```text
error: incompatible types: CAP#1 cannot be converted to Integer
```

Fix: `Object first = numbers.get(0);`.

**Trap 4: a wildcard after `new`.**

```java
List<?> anything = new ArrayList<?>();
```

```text
error: unexpected type
  required: class or interface without bounds
  found:    ?
```

Fix: `new ArrayList<String>()`, or the diamond.

**Trap 5: `List<Object>` as "a list of anything".**

```java
static int count(List<Object> items) {
```

```java
List<String> codes = List.of("KB-21", "MS-10");
System.out.println(count(codes));
```

```text
error: method count in class Trap05 cannot be applied to given types;
  reason: argument mismatch; List<String> cannot be converted to List<Object>
```

Fix: `List<?>`.

**Trap 6: `poll()` as the test for "empty" on a `LinkedList`.**

```java
Deque<String> orders = new LinkedList<>();
orders.add(null);
orders.add("O-2");
int served = 0;
while (orders.poll() != null) {
    served++;
}
System.out.println(served + " " + orders.size());
```

Prints `0 1`: the first `poll()` returns the `null` element, and the loop ends with one order still waiting. Fix: test `isEmpty()`; better, an `ArrayDeque`, which would have rejected the `null`.

**Trap 7: `super` on a type parameter.**

```java
static <T super Integer> void fill(List<T> target) {
```

```text
error: > expected
```

Fix: a wildcard, `List<? super Integer> target`.

**Trap 8: `@SafeVarargs` on a method that can be overridden.**

```java
@SafeVarargs
int count(List<String>... groups) {
```

```text
error: Invalid SafeVarargs annotation. Instance method count(List<String>...) is neither final nor private.
```

Fix: make the method `final`, `private` or `static`.

**Trap 9: writing back into a `List<?>`.**

```java
static void swapEnds(List<?> list) {
    Object first = list.get(0);
    list.set(0, list.get(list.size() - 1));
```

```text
error: method set in interface List<E> cannot be applied to given types;
  reason: argument mismatch; Object cannot be converted to CAP#1
```

Even an element that has just come out of the list cannot go back in: once it is read, the compiler only knows it as an `Object`. Fix: give the unknown type a name, `static <T> void swapEnds(List<T> list)`.

## Worked Trace

**The queue.** `FulfillmentWorkQueue` schedules with `addLast` and expedites with `offerFirst`:

| Call | Deque afterwards |
| --- | --- |
| `schedule(standardOne)` | `[O-1101]` |
| `schedule(standardTwo)` | `[O-1101, O-1102]` |
| `expedite(urgent)` | `[O-1100, O-1101, O-1102]` |
| `next()`, which is `pollFirst()` | returns `O-1100`; `[O-1101, O-1102]` |
| `lastScheduled()`, which is `peekLast()` | returns `O-1102`; unchanged |

That is the first line of the output. The remaining jobs are printed by the `toString` that the record generates.

**The stack.** `FulfillmentHistory` records with `push`. After `PACKED` and `LABELED`, the deque is `[LABELED, PACKED]`. `undo()` is `pop()` and returns `LABELED`; `latest()` is `peek()` and returns `PACKED`.

**The generic methods.**

```java
List<FulfillmentJob> combined = GenericTransfers.combine(firstWave, secondWave);
List<Object> audit = new ArrayList<>();
GenericTransfers.copy(combined, audit);
```

- `combine` takes `List<? extends T>...`, a generic varargs parameter, and carries `@SafeVarargs`, which is allowed because it is static. It returns three jobs.
- `copy(List<? extends T> source, List<? super T> destination)` is called with a `List<FulfillmentJob>` and a `List<Object>`. `T` can be `FulfillmentJob`: the source is a list of exactly that, and `Object` is a supertype of it.
- `greatest` returns the largest job by natural order. `FulfillmentJob` compares the priority first, and `O-1100` has priority 9.
- `total(List<? extends Number> values)` is called with `List.of(1250, 499L, 2.5)`: an `Integer`, a `Long` and a `Double`. Their common supertype is found by the compiler, and it is a subtype of `Number`, so the list fits. 1250 + 499 + 2.5 is 1751.5.

**The empty deque.** The last line calls `next()` twice more, which takes the two remaining jobs, and then `lastScheduled()` on the empty deque: `peekLast()` returns `null`.

## Quiz

Every question has a file in [`quiz/`](quiz). Decide on your answer first, then run the file, for example `java quiz/Q01.java`.

1. What does this code print? (Objective: Working with Arrays and Collections)

```java
import java.util.ArrayDeque;
import java.util.Deque;

public class Q01 {
    public static void main(String[] args) {
        Deque<Integer> deque = new ArrayDeque<>();
        deque.add(1);
        deque.push(2);
        deque.offer(3);
        deque.offerFirst(4);
        deque.addLast(5);
        System.out.println(deque + " " + deque.peek() + deque.pollLast() + deque.pop() + deque.remove()
                + deque.peekLast() + deque.size());
    }
}
```

- [ ] A. `[4, 2, 1, 3, 5] 454232`
- [ ] B. `[1, 2, 3, 4, 5] 151242`
- [ ] C. `[4, 2, 1, 3, 5] 455432`
- [ ] D. `[5, 4, 3, 2, 1] 515432`
- [ ] E. `[4, 2, 1, 3, 5] 454233`

<details><summary>Show answer</summary>

A. `add(1)`: `[1]`. `push(2)` goes to the front: `[2, 1]`. `offer(3)` goes to the back: `[2, 1, 3]`. `offerFirst(4)`: `[4, 2, 1, 3]`. `addLast(5)`: `[4, 2, 1, 3, 5]`. Then `peek` shows 4, `pollLast` takes 5, `pop` takes 4, `remove` takes 2, `peekLast` shows 3, and two elements are left. B adds everything at the back. C lets `pop` take from the back. D adds everything at the front. E miscounts what was removed.

[Read more](#deque-method-families)
</details>

<br>

2. What does this code print? (Objective: Working with Arrays and Collections)

```java
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.NoSuchElementException;

public class Q02 {
    public static void main(String[] args) {
        Deque<String> empty = new ArrayDeque<>();
        for (int attempt = 1; attempt <= 7; attempt++) {
            try {
                Object result = switch (attempt) {
                    case 1 -> empty.poll();
                    case 2 -> empty.pop();
                    case 3 -> empty.peekLast();
                    case 4 -> empty.getFirst();
                    case 5 -> empty.pollFirst();
                    case 6 -> empty.element();
                    default -> empty.removeLast();
                };
                System.out.print(result + " ");
            } catch (NoSuchElementException problem) {
                System.out.print(attempt + " ");
            }
        }
        System.out.println();
    }
}
```

- [ ] A. `null 2 null 4 null 6 7`
- [ ] B. `1 2 3 4 5 6 7`
- [ ] C. `null null null 4 null 6 7`
- [ ] D. `null 2 null 4 null null 7`
- [ ] E. `null 2 3 4 null 6 7`

<details><summary>Show answer</summary>

A. On an empty deque, every method that starts with `poll` or `peek` returns `null`: attempts 1, 3 and 5. `pop`, `getFirst`, `element` and `removeLast` throw `NoSuchElementException`: attempts 2, 4, 6 and 7. B lets everything throw. C takes `pop` for a special-value method. D does the same for `element`. E lets `peekLast` throw.

[Read more](#deque-method-families)
</details>

<br>

3. What is the result? (Objective: Working with Arrays and Collections)

```java
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.LinkedList;

public class Q03 {
    static String fill(Deque<String> deque) {
        deque.offer("a");
        deque.push(null);
        deque.offer("b");
        return deque.size() + "" + deque.peek() + deque.peekLast();
    }

    public static void main(String[] args) {
        System.out.println(fill(new LinkedList<>()));
        System.out.println(fill(new ArrayDeque<>()));
    }
}
```

- [ ] A. `3nullb`, then a `NullPointerException`
- [ ] B. `3nullb`, then `3nullb`
- [ ] C. A `NullPointerException`, and nothing is printed
- [ ] D. `3anull`, then a `NullPointerException`
- [ ] E. `2ab`, then `2ab`

<details><summary>Show answer</summary>

A. A `LinkedList` accepts `null`. `push(null)` puts it at the front, so there are three elements, the first is `null` and the last is `b`. An `ArrayDeque` throws `NullPointerException` at `push(null)`, before its line is printed. B lets `ArrayDeque` accept `null`. C lets `LinkedList` reject it. D puts the pushed element at the back. E drops the `null` silently.

[Read more](#stack-and-queue-use)
</details>

<br>

4. Choose three. Which lines do not compile? (Objective: Working with Arrays and Collections)

```java
import java.util.ArrayList;
import java.util.List;

public class Q04 {
    public static void main(String[] args) {
        List<Number> a = new ArrayList<Integer>();
        List<? extends Number> b = new ArrayList<Integer>();
        List<? super Integer> c = new ArrayList<Number>();
        List<? super Number> d = new ArrayList<Integer>();
        List<?> e = new ArrayList<String>();
        List<Object> f = new ArrayList<String>();
        ArrayList<Number> g = new ArrayList<>();
        System.out.println("" + a + b + c + d + e + f + g);
    }
}
```

- [ ] A. `List<Number> a = new ArrayList<Integer>();`
- [ ] B. `List<? extends Number> b = new ArrayList<Integer>();`
- [ ] C. `List<? super Integer> c = new ArrayList<Number>();`
- [ ] D. `List<? super Number> d = new ArrayList<Integer>();`
- [ ] E. `List<?> e = new ArrayList<String>();`
- [ ] F. `List<Object> f = new ArrayList<String>();`

<details><summary>Show answer</summary>

A, D and F. A and F are invariance: a list of a subtype is not a list of the supertype. In D, `? super Number` accepts lists of `Number` or of `Object`; `Integer` is below `Number`, not above it. B compiles: `Integer` is a subtype of `Number`. C compiles: `Number` is a supertype of `Integer`. E compiles: the unbounded wildcard accepts every list.

[Read more](#lower-bounded-wildcards)
</details>

<br>

5. Choose three. Which lines of `move` do not compile? (Objective: Working with Arrays and Collections)

```java
import java.util.ArrayList;
import java.util.List;

public class Q05 {
    static void move(List<? extends Number> source, List<? super Integer> target) {
        Number n = source.get(0);
        source.add(3);
        source.add(null);
        target.add(3);
        Integer i = target.get(0);
        Object o = target.get(0);
        target.add(2.5);
        System.out.println("" + n + i + o);
    }

    public static void main(String[] args) {
        move(new ArrayList<>(List.of(1)), new ArrayList<Number>(List.of(2)));
    }
}
```

- [ ] A. `Number n = source.get(0);`
- [ ] B. `source.add(3);`
- [ ] C. `source.add(null);`
- [ ] D. `target.add(3);`
- [ ] E. `Integer i = target.get(0);`
- [ ] F. `target.add(2.5);`

<details><summary>Show answer</summary>

B, E and F. Nothing but `null` can be added through `? extends`, since the list might be a `List<Double>`. A read through `? super Integer` gives an `Object`, since the list might be a `List<Object>`. And a `Double` cannot be added through `? super Integer`, since the list might be a `List<Integer>`. A compiles: every element is at least a `Number`. C compiles: `null` fits any type. D compiles: every list that the type accepts can hold an `Integer`.

[Read more](#upper-bounded-wildcards)
</details>

<br>

6. What does this code print? (Objective: Working with Arrays and Collections)

```java
import java.util.ArrayList;
import java.util.List;

public class Q06 {
    static double total(List<? extends Number> values) {
        double sum = 0;
        for (Number value : values) {
            sum += value.intValue();
        }
        return sum;
    }

    public static void main(String[] args) {
        List<Integer> integers = new ArrayList<>(List.of(1, 2));
        List<? extends Number> view = integers;
        integers.add(3);
        List<Double> doubles = List.of(1.9, 2.9);
        System.out.println(view.size() + " " + total(view) + " " + total(doubles) + " " + total(List.of(7L)));
    }
}
```

- [ ] A. `3 6.0 3.0 7.0`
- [ ] B. `2 3.0 4.8 7.0`
- [ ] C. `3 6.0 4.8 7.0`
- [ ] D. `3 6 3 7`
- [ ] E. It does not compile, because `total(doubles)` passes a `List<Double>`.

<details><summary>Show answer</summary>

A. `view` and `integers` refer to the same list, so the 3 added through `integers` is visible through `view`: three elements, sum 6. `intValue()` cuts off the fraction, so 1.9 and 2.9 count as 1 and 2. The sum is kept in a `double` and prints with `.0`. B treats `view` as a copy. C adds the full values. D prints a `double` like an `int`. E is wrong: `List<? extends Number>` accepts a list of any subtype of `Number`.

[Read more](#upper-bounded-wildcards)
</details>

<br>

7. Choose two. Which calls do not compile? (Objective: Working with Arrays and Collections)

```java
import java.util.ArrayList;
import java.util.List;

public class Q07 {
    static <T> void copy(List<? extends T> source, List<? super T> target) {
        target.addAll(source);
    }

    public static void main(String[] args) {
        List<Integer> integers = new ArrayList<>(List.of(1));
        List<Number> numbers = new ArrayList<>();
        List<Object> objects = new ArrayList<>();
        List<String> strings = new ArrayList<>(List.of("x"));
        copy(integers, numbers);
        copy(integers, objects);
        copy(numbers, integers);
        copy(integers, integers);
        copy(strings, numbers);
        copy(strings, objects);
        System.out.println(numbers.size() + objects.size());
    }
}
```

- [ ] A. `copy(integers, numbers);`
- [ ] B. `copy(integers, objects);`
- [ ] C. `copy(numbers, integers);`
- [ ] D. `copy(integers, integers);`
- [ ] E. `copy(strings, numbers);`
- [ ] F. `copy(strings, objects);`

<details><summary>Show answer</summary>

C and E. A call compiles when some type `T` exists such that the source is a list of `T` or of a subtype, and the target a list of `T` or of a supertype. From `Number` down to `Integer` there is none. From `String` to `Number` there is none either, since neither is a supertype of the other. A works with `T` as `Integer` or `Number`. B and F work because `Object` is above everything. D works with `T` as `Integer`.

[Read more](#producers-and-consumers)
</details>

<br>

8. What does this code print? (Objective: Working with Arrays and Collections)

```java
import java.util.ArrayList;
import java.util.List;

public class Q08 {
    static String show(List<?> list) {
        Object first = list.isEmpty() ? "empty" : list.get(0);
        list.remove(first);
        list.add(null);
        return first + ":" + list.size();
    }

    public static void main(String[] args) {
        List<String> codes = new ArrayList<>(List.of("kb", "ms"));
        List<Integer> numbers = new ArrayList<>();
        System.out.println(show(codes) + " " + show(numbers) + " " + show(codes) + " " + codes + numbers);
    }
}
```

- [ ] A. `kb:2 empty:1 ms:2 [null, null][null]`
- [ ] B. `kb:2 empty:0 ms:2 [null, null][]`
- [ ] C. `kb:3 empty:1 kb:4 [kb, ms, null, null][null]`
- [ ] D. `kb:2 empty:2 ms:2 [null, null][empty, null]`
- [ ] E. It does not compile, because `list.add(null)` adds to a `List<?>`.

<details><summary>Show answer</summary>

A. Through `List<?>`, `remove(Object)` is allowed and `null` can be added. First call: `kb` is removed and `null` added, size 2. The list of numbers is empty; `remove("empty")` finds nothing, `null` is added, size 1. Third call: `ms` is removed, a second `null` is added, size 2. B refuses the `null`. C lets `remove` do nothing. D adds the text `empty` to a list of `Integer`, which `List<?>` would never allow. E is wrong: `null` is the one value that may be added.

[Read more](#unbounded-wildcards)
</details>

<br>

9. Choose two. Which methods do not compile? (Objective: Working with Arrays and Collections)

```java
import java.util.List;

public class Q09 {
    @SafeVarargs
    static <T> int one(T... items) {
        return items.length;
    }

    @SafeVarargs
    final <T> int two(T... items) {
        return items.length;
    }

    @SafeVarargs
    <T> int three(T... items) {
        return items.length;
    }

    @SafeVarargs
    private <T> int four(T... items) {
        return items.length;
    }

    @SafeVarargs
    static <T> int five(List<T> items) {
        return items.size();
    }

    public static void main(String[] args) {
        Q09 quiz = new Q09();
        System.out.println(one(1, 2) + quiz.two(1) + quiz.three(1) + quiz.four(1) + five(List.of(1)));
    }
}
```

- [ ] A. `one`
- [ ] B. `two`
- [ ] C. `three`
- [ ] D. `four`
- [ ] E. `five`

<details><summary>Show answer</summary>

C and E. `three` is an instance method that is neither final nor private, so a subclass could override it, and the annotation is not allowed there. `five` has no varargs parameter. `one` is static, `two` is final and `four` is private: all three are places where `@SafeVarargs` may stand.

[Read more](#generic-varargs-and-safevarargs)
</details>

<br>

10. What does this code print? (Objective: Working with Arrays and Collections)

```java
import java.util.List;

public class Q10 {
    static class Crate implements Comparable<Crate> {
        final int weight;

        Crate(int weight) {
            this.weight = weight;
        }

        @Override
        public int compareTo(Crate other) {
            return Integer.compare(weight, other.weight);
        }
    }

    static class Pallet extends Crate {
        Pallet(int weight) {
            super(weight * 10);
        }
    }

    static <T extends Comparable<? super T>> T top(List<? extends T> items) {
        T best = items.get(0);
        for (T item : items) {
            if (item.compareTo(best) >= 0) {
                best = item;
            }
        }
        return best;
    }

    public static void main(String[] args) {
        List<Pallet> pallets = List.of(new Pallet(3), new Pallet(1));
        List<Crate> crates = List.of(new Crate(20), new Pallet(2), new Crate(5));
        Pallet pallet = top(pallets);
        Crate crate = top(crates);
        System.out.println(pallet.weight + " " + crate.weight + " " + crate.getClass().getSimpleName() + " "
                + top(List.of("b", "a")));
    }
}
```

- [ ] A. `30 20 Pallet b`
- [ ] B. `30 20 Crate b`
- [ ] C. `3 20 Pallet b`
- [ ] D. `30 5 Crate a`
- [ ] E. It does not compile, because `Pallet` does not implement `Comparable<Pallet>`.

<details><summary>Show answer</summary>

A. The `Pallet` constructor multiplies the weight by 10, so the pallets weigh 30 and 10. In the second list the weights are 20, 20 and 5; the test is `>=`, so of the two elements with weight 20 the later one wins, and that is the `Pallet`. `getClass()` reports the class of the object, whatever the type of the variable. Of the strings, `b` is the greater. B keeps the first of two equal elements. C forgets the constructor. D returns the smallest. E is wrong: the bound is `Comparable<? super T>`, and `Pallet` is a `Comparable<Crate>`, which is exactly the case the wildcard is there for.

[Read more](#producers-and-consumers)
</details>

## Practice Lab

Write `ReturnsDesk.java` in a folder of your own: one class with a `main` method and three static methods.

1. `totalWeight` takes a collection of any kind of number and returns the sum as a `double`.
2. `moveAll` takes a deque to empty and a collection to fill, takes the elements from the front of the deque one by one, adds each to the collection, and returns how many it moved. It must compile for a `Deque<String>` with a `List<Object>`, and for a `Deque<Integer>` with a `List<Number>`. Write its header yourself.
3. `greatest` takes a collection and returns its greatest element by natural order, or `null` if it is empty. It must also work for a class that inherits `compareTo` from its superclass.
4. In `main`, create a deque `waiting`. Add `R-1` and `R-2` at the back, `R-0 urgent` at the front, and `R-3` at the back. Print the deque, its first and its last element.
5. Create a second deque `done` and use it as a stack: take two returns from the front of `waiting` and push each onto `done`. Print both deques.
6. Undo the last step: pop from `done` and put the return back at the front of `waiting`. Print the top of `done` without removing it, and `waiting`.
7. Create a `List<Object>` named `archive`. On one line, print the result of `moveAll` from `waiting`, of `moveAll` from `done`, the archive, and the result of `pollFirst()` on `waiting`.
8. Create a deque of the weights 250, 1200 and 80 and a `List<Number>` that starts with 0.5. On one line, print the total weight of the deque, its greatest element, the result of `moveAll` from the deque into the list, the list, the total weight of the list, and the greatest element of the now empty deque.
9. Write down the five lines you expect before you run it with `java ReturnsDesk.java`.
10. Change the header of `moveAll` to use `Deque<T>` and `Collection<T>` without wildcards. Which of your calls stop compiling? Then try to call `greatest(allWeights)` and explain the compiler's refusal.

Try it before you open the model solution in [`solution/ReturnsDesk.java`](solution/ReturnsDesk.java). The expected output is written in the comment at the top of that file.

## What Next

[Unit 26](../26-functional-interfaces-and-lambdas/unit-26.md) begins the part on lambdas and streams. The lambdas you have read in the last units, in `removeIf`, `computeIfAbsent` and `Comparator`, are explained there from the ground up.
