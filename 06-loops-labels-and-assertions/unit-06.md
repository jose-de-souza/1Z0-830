[Index](../README.md)

# Loops, Labels, and Assertions

## Goal

Loops repeat work, labels direct `break` and `continue` through nesting, and assertions test assumptions during development. These rules are often combined in short output questions.

## First Mental Model

A loop repeats a statement while a continuation rule permits another iteration. For every loop, identify initialization, condition, body, update, and exit path. Trace those parts in execution order rather than reading only top to bottom.

In this unit's warehouse feature, each loop form owns a different repeated operation: total ready units, locate pending work, retry a scan, and traverse aisle bins.

## Glossary

| Word | Meaning in this unit |
| --- | --- |
| loop | A construct that can execute a statement repeatedly. |
| iteration | One execution of a loop body. |
| initializer | Setup performed before repetition begins. |
| condition | A Boolean expression deciding whether repetition continues. |
| update | Work performed between counted-loop iterations. |
| enhanced `for` | A loop that visits each array or `Iterable` element. |
| `break` | Exits a loop or switch. |
| `continue` | Skips the remainder of the current loop iteration. |
| label | A name attached to a statement and targeted by labeled transfer. |
| assertion | An optional development-time invariant check. |

## Run This Unit Independently

Open a terminal in this unit's directory:

```sh
javac ShipmentTask.java FulfillmentBatchProcessor.java WarehouseApplication.java
java WarehouseApplication
java -ea WarehouseApplication
```

Expected output from both launches:

```text
Ready units: 3
First pending order: ORD-102
Scan attempts: 3
Inspected bins: 7
```

`ShipmentTask` carries work data, `FulfillmentBatchProcessor` owns repeated operations, and `WarehouseApplication` supplies one batch and checks development invariants.

## Reading the Example

Trace each operation separately:

1. `totalReadyUnits` uses an enhanced `for` to visit all three tasks. The pending task triggers `continue`, so only unit counts `2` and `1` reach the accumulator, producing `3`.
2. `firstPendingOrder` starts `index` at zero. The `while` condition confirms index zero exists and is ready, then increments to one. Task one is pending, so the condition becomes false and the method returns `ORD-102`.
3. `scanAttempts` uses `do/while`. It reads `false`, then `false`, then `true`, incrementing after each attempt. The true result stops repetition after three attempts.
4. `inspectedBins` enters a three-by-three nested traversal. Aisle one contributes three bins. Aisle two contributes bin one, then blocked bin two executes `continue aisleLoop`, skipping bin three and advancing to aisle three. Aisle three contributes three, for a total of seven.
5. The two assertions evaluate only under `java -ea`. Both conditions are true, so enabled assertions produce no extra output.

The record syntax generates `ShipmentTask` accessors and is developed in Unit 15. Arrays are developed fully in Unit 18; here, read them as fixed batches whose elements an index or enhanced loop can visit.

## Loop Forms

`while` tests before its body and may run zero times. `do` tests after its body and therefore runs at least once. A `for` has initialization, condition, update, and body; `continue` skips to the update before the condition is retested. The enhanced for loop reads elements from an array or `Iterable` but does not expose an index.

## Labels and Assertions

A label prefixes a statement, usually a loop. `break label` exits the labeled statement; `continue label` must target an enclosing loop and starts its next iteration. An unlabeled transfer targets the nearest compatible construct.

`assert condition;` and `assert condition : detail;` evaluate only when assertions are enabled. A false enabled condition throws `AssertionError`; the detail expression is evaluated only after the condition fails. Assertions must not perform required validation or side effects because normal launches usually disable them.

## Compare Loop Forms and Transfers

| Form | Condition timing | Minimum iterations | Best fit |
| --- | --- | ---: | --- |
| `while` | Before each body | 0 | Repeat while state remains true. |
| `do/while` | After each body | 1 | Perform one attempt before deciding whether to retry. |
| Basic `for` | Before each body; update after body | 0 | Index or counter-controlled traversal. |
| Enhanced `for` | One element per iteration | 0 | Read every array or `Iterable` element. |

| Transfer | Target | Next action |
| --- | --- | --- |
| `break;` | Nearest loop or switch | Continue after that construct. |
| `continue;` | Nearest loop | Run the basic `for` update, then retest; other loops retest appropriately. |
| `break label;` | Labeled enclosing statement | Continue after the labeled statement. |
| `continue label;` | Labeled enclosing loop | Begin that loop's next iteration. |
| `return` | Current method | Give control to the caller. |

The three basic `for` header expressions are optional, so `for (;;) {}` is legal and normally infinite. The enhanced form has no index variable; use a basic loop when the index is part of the behavior.

## Boundary and Failure Cases

A `while` body may never run. A `do/while` body always runs once, which means `scanAttempts` requires a nonempty array: an empty input attempts index zero and throws `ArrayIndexOutOfBoundsException`. The current service treats nonempty scanner results and non-null task arrays as preconditions.

Loop progress must eventually change the condition or transfer control. Forgetting `index++` in `firstPendingOrder` would create an infinite loop when the first task is ready. Updating the wrong nested-loop variable can also prevent termination or skip work.

In a basic `for`, `continue` still executes the update expression before retesting the condition. A labeled `continue aisleLoop` skips the inner loop remainder and then performs the outer loop's update. A labeled `break aisleLoop` would instead exit both loops immediately.

Enhanced `for` variables receive each element value. Reassigning the loop variable does not replace an array element, though mutating an object reached through that reference can affect the object. Structural collection modification is covered with collections later.

Assertions can disappear entirely at runtime. `assert attempts++ > 0;` is defective because enabling assertions changes program state. Required argument checks, inventory rules, and security decisions must execute regardless of `-ea`.

## Exam-Level Combinations

Build a trace table with one row per condition check or body execution. Include initializer, condition result, body effects, transfer, update, and next value.

For `for (int i = 0; i < 4; i++) { if (i == 1) continue; total += i; }`, the body adds `0`, skips `1`, adds `2`, and adds `3`. The update still runs after `continue`, so the loop terminates with total `5` and `i` out of scope.

For nested loops with `continue outer`, stop tracing the inner loop immediately, perform the outer update, and retest the outer condition. With `break outer`, continue after the entire labeled loop instead.

Definite assignment and reachability can combine with loops. `while (true) { break; }` can complete normally, while `while (true) {}` cannot. Code immediately after an unconditional infinite loop is unreachable and fails compilation unless a reachable transfer allows exit.

For `int count = 0; assert ++count > 0 : ++count;`, count remains zero when assertions are disabled. When enabled, the condition increments it to one and succeeds, so the detail expression does not run. This is legal but poor design because behavior changes with assertion status.

## Practical Design Tradeoffs

`totalReadyUnits` uses enhanced `for` because every task matters and no index is needed. `firstPendingOrder` uses `while` because searching stops at the first mismatch. `scanAttempts` uses `do/while` because a scanner must make an initial attempt. The nested basic loops model coordinates whose aisle and bin numbers are part of the rule.

Small loops with named methods make exit conditions visible and testable. A single large loop performing totals, searches, retries, and traversal would mix stopping rules and make `break` or `continue` harder to reason about.

Labels are valuable for escaping or advancing structured nested traversal, but frequent labels can signal that behavior should be extracted into a method where `return` communicates the exit more directly.

The application uses assertions for internal facts derived from trusted configuration. Future validation must use ordinary decisions and exceptions so invalid external requests are rejected even when assertions are disabled.

## Exam Traps

- A `do` loop body executes once even with a false condition.
- `break` exits the nearest loop or switch unless labeled.
- `continue` is not legal in a standalone switch.
- Assertions are disabled in normal JVM launches.
- A basic `for` update executes after `continue` targets that loop.
- An enhanced `for` does not provide an index and reassignment does not replace an array element.
- A labeled `continue` must target a loop; a labeled `break` may target another enclosing statement.
- Assertion detail expressions run only when assertions are enabled and the condition is false.

## Quiz

Answer each option independently before opening feedback.

1. Which loop form guarantees that its body executes at least once?

   - [ ] A. `while`
   - [ ] B. `do`
   - [ ] C. enhanced `for`
   - [ ] D. counted `for`

<details>
<summary>Show answer</summary>

B. A `do` loop evaluates its condition after its first body execution.

[Read more](#loop-forms)

</details>

<br>

2. Choose two. Which statements can use a loop label?

   - [ ] A. `break outer;`
   - [ ] B. `continue outer;`
   - [ ] C. `return outer;`
   - [ ] D. `goto outer;`

<details>
<summary>Show answer</summary>


A and B. Java has no general `goto`; labeled `break` and `continue` have defined loop or switch control-flow meanings.

[Read more](#labels-and-assertions)

</details>

<br>

3. Which JVM command enables assertions for `WarehouseApplication`?

   - [ ] A. `java -assert WarehouseApplication`
   - [ ] B. `java -ea WarehouseApplication`
   - [ ] C. `javac -ea WarehouseApplication.java`
   - [ ] D. Assertions are always enabled.

<details>
<summary>Show answer</summary>

B. `-ea` means enable assertions. The normal launcher leaves them disabled.

[Read more](#labels-and-assertions)

</details>

<br>

4. What is printed?

```java
int total = 0;
for (int number = 0; number < 4; number++) {
    if (number == 1) continue;
    total += number;
}
System.out.println(total);
```

   - [ ] A. `3`
   - [ ] B. `4`
   - [ ] C. `5`
   - [ ] D. The loop never terminates.

<details>
<summary>Show answer</summary>

C. The loop adds 0, skips 1, adds 2 and 3, and still performs the update after `continue`.

[Read more](#exam-level-combinations)

</details>

<br>

5. What happens when this loop begins with `ready` equal to `true`?

```java
while (ready) {
    System.out.print("scan");
}
```

   - [ ] A. It prints once.
   - [ ] B. It prints nothing.
   - [ ] C. It normally repeats forever because the condition never changes.
   - [ ] D. It does not compile.

<details>
<summary>Show answer</summary>

C. No body operation changes `ready` or exits the loop.

[Read more](#boundary-and-failure-cases)

</details>

<br>

6. In nested loops, what does `continue outer;` do when `outer` labels the enclosing loop?

   - [ ] A. Starts the inner loop's next iteration
   - [ ] B. Exits both loops
   - [ ] C. Starts the outer loop's next iteration
   - [ ] D. Returns from the method

<details>
<summary>Show answer</summary>

C. It abandons the remaining inner work and advances the labeled outer loop.

[Read more](#compare-loop-forms-and-transfers)

</details>

<br>

7. What is the minimum number of times a `do/while` body executes?

   - [ ] A. Zero
   - [ ] B. One
   - [ ] C. Two
   - [ ] D. It depends on the compiler.

<details>
<summary>Show answer</summary>

B. The first condition check occurs after the body.

[Read more](#loop-forms)

</details>

<br>

8. What happens to `count` when assertions are disabled?

```java
int count = 0;
assert ++count > 0;
```

   - [ ] A. It becomes `1`.
   - [ ] B. It remains `0`.
   - [ ] C. Compilation fails.
   - [ ] D. `AssertionError` is thrown.

<details>
<summary>Show answer</summary>

B. The assertion expression is not evaluated when assertions are disabled.

[Read more](#labels-and-assertions)

</details>

<br>

9. Which statement about an enhanced `for` loop over an array is true?

   - [ ] A. It exposes the current array index automatically.
   - [ ] B. Reassigning its loop variable replaces the current array element.
   - [ ] C. It visits each element in array order unless control transfers.
   - [ ] D. It cannot use `break` or `continue`.

<details>
<summary>Show answer</summary>

C. The loop variable receives each element value; no index is exposed automatically.

[Read more](#boundary-and-failure-cases)

</details>

<br>

10. Which statement can exit an enclosing labeled loop completely?

   - [ ] A. `continue outer;`
   - [ ] B. `break outer;`
   - [ ] C. `yield outer;`
   - [ ] D. `goto outer;`

<details>
<summary>Show answer</summary>

B. A labeled `break` continues after the labeled statement.

[Read more](#compare-loop-forms-and-transfers)

</details>

## Debugging

For a loop that executes too often or not at all, record initializer, condition, body, transfer, update, and resulting values for each iteration. In nested loops, keep separate rows for each loop variable and mark the exact target of every `break` or `continue`.

If the warehouse scan fails on empty input, identify that `do/while` reads before its first condition test. If pending-order search hangs, verify that each true-condition path advances `index`. If bin totals differ, trace whether labeled `continue` skipped only the inner remainder or exited the full traversal.

If assertions appear inactive, rerun with `java -ea WarehouseApplication`. Do not move required validation or state changes into assertions; compare enabled and disabled runs to prove ordinary behavior is identical.

## Practice Lab

**Challenge:** Add a `BatchAllocationService.java` that allocates ready shipment units across a fixed array of packing stations.

1. Use an enhanced `for` to total ready task units.
2. Use a basic `for` with station indexes to allocate one unit at a time.
3. Use `while` to find the next station with remaining capacity.
4. Use `do/while` for at least one packing-label attempt.
5. Use labeled `break` when all units are allocated and labeled `continue` when a station is unavailable.
6. Add side-effect-free assertions that allocated units never exceed ready units or total station capacity.
7. Run with and without `-ea` and confirm identical valid output.

**Verify:** Trace a batch with zero ready tasks, exact capacity, and more units than capacity. Explain every termination condition and labeled transfer.

**Deliverable:** The existing warehouse feature plus `BatchAllocationService.java`, with labeled output for allocations and unallocated units.

**Requirements:** Keep batch logic out of `WarehouseApplication`. Write expected output first, compile all Unit 06 files after each change, and keep assertions free of required effects.
