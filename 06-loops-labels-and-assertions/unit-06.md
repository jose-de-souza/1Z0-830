# Loops, Labels, and Assertions

## Goal

Loops repeat work, labels direct `break` and `continue` through nesting, and assertions test assumptions during development. These rules are often combined in short output questions.

## Run This Unit Independently

Open a terminal in this unit's directory:

```text
javac LoopsExample.java
java LoopsExample
```

## Loop Forms

`while` tests before its body and may run zero times. `do` tests after its body and therefore runs at least once. A `for` has initialization, condition, update, and body; `continue` skips to the update before the condition is retested. The enhanced for loop reads elements from an array or `Iterable` but does not expose an index.

## Labels and Assertions

A label prefixes a statement, usually a loop. `break label` exits that statement; `continue label` must target an enclosing loop and starts its next iteration. The example labels the outer loop and skips the remaining columns for row two. `assert` evaluates only when assertions are enabled with `-ea`; it must not perform required validation or effects.

## Reading the Example

The nested loops count visits to each row and column, but the labeled `continue outer` stops row `2` when `column` is `2`. Seven increments reach `total`, the assertion passes when enabled, and the program prints `7`.

## First Mental Model

A loop repeats a block. Identify the starting value, the condition that keeps repetition going, and the update that moves toward stopping.

## Glossary

| Word | Meaning in this unit |
| --- | --- |
| iteration | One execution of a loop body. |
| label | A name attached to a statement or loop. |
| assertion | A development-time check enabled with `-ea`. |
| continue | A statement that starts the next loop iteration. |

## Exam Traps

- A `do` loop body executes once even with a false condition.
- `break` exits the nearest loop or switch unless labeled.
- `continue` is not legal in a standalone switch.
- Assertions are disabled in normal JVM launches.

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

</details>

<br>

3. Which JVM command enables assertions for `LoopsExample`?

   - [ ] A. `java -assert LoopsExample`
   - [ ] B. `java -ea LoopsExample`
   - [ ] C. `javac -ea LoopsExample.java`
   - [ ] D. Assertions are always enabled.

<details>
<summary>Show answer</summary>

B. `-ea` means enable assertions. The normal launcher leaves them disabled.

</details>

## Debugging

For a loop that executes too often or not at all, record the initializer, condition, body, and update for each iteration. If assertions appear inactive, rerun with `-ea`; do not replace required validation with assertions.

## Practice Lab

**Challenge:** Extend `LoopsExample` into a small multiplication-table tracer.

1. Replace the `total++` statement with a print of `row * column`.
2. Preserve the labeled `continue outer` condition so the second row stops when the column reaches two.
3. Run the program with and without `-ea`, then write down whether the assertion changes normal output.
4. Change the condition to `row == 3 && column == 1`; predict the exact lines that disappear before running the code.

**Verify:** explain why a labeled `continue` jumps to the outer loop's update and condition rather than the next inner-loop column.

**Deliverable:** A modified, independently compiling version of this unit's example that demonstrates the requested behavior.

**Requirements:** Write the expected result first. Make one change at a time, compile after each change, and record the actual output or compiler error.
