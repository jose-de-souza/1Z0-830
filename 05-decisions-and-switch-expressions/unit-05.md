# Control Flow

## Goal

Control flow decides which statement executes and how often. It is a high-value 1Z0-830 area because Java has precise rules for reachability, labels, `switch`, and loop updates.

## Run This Unit Independently

Open this directory and run only its example:

```sh
javac ControlFlowExample.java
java ControlFlowExample
```

## Decisions and Switches

An `if` condition must be `boolean`; Java does not treat `0`, a nonempty string, or an object reference as true. An `if` without braces controls exactly one following statement. The nearest unmatched `if` owns an `else`, so braces are the reliable way to document intention.

Traditional `switch` statements select a label and may fall through until `break`, `return`, `throw`, or the switch ends. A `switch` expression produces a value and must always be exhaustive. Arrow rules (`case value -> result`) do not fall through. A block rule uses `yield value` to provide its result. A `default` rule usually supplies exhaustiveness, but it can be omitted when the compiler can prove that all possible values are covered, such as all constants of an enum or all permitted subtypes of a sealed hierarchy. Exhaustive type coverage does not include `null`; add `case null` when null should produce a value.

The integer switch uses `default` and throws from it, which is permitted because `throw` does not need to yield a value. A second switch covers every `Status` enum constant and therefore needs no `default`. The loop update still executes after `continue`, so the total is $1+2+4=7$.

## Loops, Labels, and Assertions

`while` checks before the body and can execute zero times. `do` checks after the body and therefore executes at least once. A basic `for` has initialization, condition, update, and body; any of the first three parts can be omitted. The enhanced `for` obtains elements from an array or `Iterable`, but it does not provide an index and is not a substitute when structural modification is needed.

`break` exits the nearest loop or switch. `continue` starts the next loop iteration. A label may target an enclosing loop, allowing `break outer;` or `continue outer;`; labels cannot jump into arbitrary code. Assertions express an internal invariant: `assert total >= 0;`. They are usually disabled unless the JVM receives `-ea`, so never use them for required input validation or public side effects.

## Reading the Example

With `day` equal to `6`, the first switch selects `"weekend"`; the exhaustive enum switch selects `"run"`. The loop skips `3`, producing `weekend: 7 action=run`.

## First Mental Model

A decision chooses one path from several possible paths. Read the condition first, then follow only the branch whose condition or case matches.

## Glossary

| Word | Meaning in this unit |
| --- | --- |
| branch | One possible path selected by a condition. |
| switch expression | A switch construct that produces a value. |
| yield | The statement that supplies a value from a switch block rule. |
| label | A name used by `break` or `continue` to target an enclosing statement. |

## Exam Traps

- `case` labels cannot duplicate a value, even through equivalent constants.
- A variable declared in one arrow rule is not visible in another rule.
- Every switch expression must be exhaustive; known enum or sealed coverage can remove the need for `default`.
- A `do` loop's condition is evaluated after its first body execution.
- `continue` is illegal in a switch unless the switch is nested inside a loop.

## Quiz

1. What prints? `int n=1; do { System.out.print(n++); } while(n<3);` 

   - [ ] A. `12` 
   - [ ] B. `123` 
   - [ ] C. `1` 
   - [ ] D. no compile

<details>
<summary>Show answer</summary>

A. The body prints one, increments to two, prints two, increments to three, then stops.

</details>

<br>

2. Choose two. Valid switch-expression outcomes are: 

   - [ ] A. `case 1: "one";` 
   - [ ] B. `case 1 -> "one";` 
   - [ ] C. `case 1 -> { yield "one"; }` 
   - [ ] D. `case 1 -> break "one";`

<details>
<summary>Show answer</summary>


B and C. Arrow expressions yield directly; a block uses `yield`.

</details>

<br>

3. Which statement is true? 

   - [ ] A. `while` always runs once. 
   - [ ] B. `continue` exits a loop. 
   - [ ] C. an assertion is guaranteed enabled. 
   - [ ] D. a `for` update runs after `continue`

<details>
<summary>Show answer</summary>

D.

</details>

## Debugging

For a wrong branch or loop total, trace the condition, selected case, body, and update in execution order. For switch-expression errors, check exhaustiveness and confirm that every block rule uses `yield` or throws.

## Practice Lab

**Challenge:** Add a score switch expression and skip one score in a loop. **Verify:** trace the selected branch and accumulator.

**Deliverable:** A modified, independently compiling version of this unit's example that demonstrates the requested behavior.

**Requirements:** Write the expected result first. Make one change at a time, compile after each change, and record the actual output or compiler error.
